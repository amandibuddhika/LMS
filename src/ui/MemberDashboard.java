package ui;

import db.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class MemberDashboard extends JFrame {

    private JTable tableBooks;
    private DefaultTableModel model;
    private JTextField txtSearch;
    private JButton btnSearch, btnLogout, btnRequest;
    private int selectedBookId = -1;

    public MemberDashboard() {
        setTitle("Member Dashboard - View Books");
        setSize(700, 600);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Search label & field
        JLabel lblSearch = new JLabel("Search:");
        lblSearch.setBounds(20, 20, 60, 25);
        add(lblSearch);

        txtSearch = new JTextField();
        txtSearch.setBounds(80, 20, 300, 25);
        add(txtSearch);

        btnSearch = new JButton("Search");
        btnSearch.setBounds(400, 20, 100, 25);
        add(btnSearch);

        // Table for books
        model = new DefaultTableModel();
        tableBooks = new JTable(model);
        model.addColumn("ID");
        model.addColumn("Title");
        model.addColumn("Author");
        model.addColumn("Category");
        model.addColumn("Quantity");

        JScrollPane scroll = new JScrollPane(tableBooks);
        scroll.setBounds(20, 60, 640, 450);
        add(scroll);

        // Request button
        btnRequest = new JButton("Request Borrow");
        btnRequest.setBounds(500, 520, 160, 30);
        add(btnRequest);

        // Logout button
        btnLogout = new JButton("Logout");
        btnLogout.setBounds(280, 520, 120, 30);
        add(btnLogout);

        // Load all books initially
        loadBooks("");

        // Table row click event
        tableBooks.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tableBooks.getSelectedRow();
                if (row >= 0) {
                    selectedBookId = Integer.parseInt(model.getValueAt(row, 0).toString());
                    String title = model.getValueAt(row, 1).toString();
                    String author = model.getValueAt(row, 2).toString();
                    String category = model.getValueAt(row, 3).toString();
                    int quantity = Integer.parseInt(model.getValueAt(row, 4).toString());

                    // Show book details
                    JOptionPane.showMessageDialog(
                            MemberDashboard.this,
                            "Title: " + title +
                            "\nAuthor: " + author +
                            "\nCategory: " + category +
                            "\nAvailable Copies: " + quantity,
                            "Book Details",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                }
            }
        });

        // Button actions
        btnSearch.addActionListener(e -> loadBooks(txtSearch.getText().trim()));
        btnLogout.addActionListener(e -> {
            this.dispose();
            new LoginForm().setVisible(true);
        });
        btnRequest.addActionListener(e -> requestBook());
    }

    // Load books from DB, optional search
    private void loadBooks(String keyword) {
        model.setRowCount(0);
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed!");
                return;
            }

            String sql = "SELECT * FROM books";
            if (!keyword.isEmpty()) {
                sql += " WHERE title LIKE ? OR author LIKE ? OR category LIKE ?";
            }

            PreparedStatement ps = conn.prepareStatement(sql);
            if (!keyword.isEmpty()) {
                String k = "%" + keyword + "%";
                ps.setString(1, k);
                ps.setString(2, k);
                ps.setString(3, k);
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("category"),
                        rs.getInt("quantity")
                });
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading books: " + ex.getMessage());
        }
    }

    // Simulate borrow request
    private void requestBook() {
        if (selectedBookId == -1) {
            JOptionPane.showMessageDialog(this, "Select a book first!");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return;

            // Check available quantity
            PreparedStatement check = conn.prepareStatement("SELECT quantity FROM books WHERE book_id=?");
            check.setInt(1, selectedBookId);
            ResultSet rs = check.executeQuery();
            if (rs.next()) {
                int qty = rs.getInt("quantity");
                if (qty <= 0) {
                    JOptionPane.showMessageDialog(this, "Sorry, this book is currently unavailable.");
                    return;
                }

                // Reduce quantity by 1 (simulate borrowing)
                PreparedStatement update = conn.prepareStatement("UPDATE books SET quantity=? WHERE book_id=?");
                update.setInt(1, qty - 1);
                update.setInt(2, selectedBookId);
                update.executeUpdate();

                JOptionPane.showMessageDialog(this, "Book borrow request successful!");
                loadBooks(""); // refresh table
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error requesting book: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MemberDashboard().setVisible(true));
    }
}