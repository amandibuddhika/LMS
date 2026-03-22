package ui;

import db.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LibrarianDashboard extends JFrame {

    // ===== THEME COLORS =====
    private final Color backgroundColor = new Color(28, 37, 65);
    private final Color panelColor = new Color(240, 244, 255);
    private final Color buttonColor = new Color(0, 102, 204);
    private final Color buttonHover = new Color(0, 76, 153);

    private JTextField txtTitle, txtAuthor, txtCategory, txtQuantity;
    private JButton btnAdd, btnUpdate, btnDelete, btnLogout;
    private JTable tableBooks;
    private DefaultTableModel model;
    private int selectedBookId = -1;

    public LibrarianDashboard() {

        setTitle("Librarian Dashboard - Manage Books");
        setSize(800, 600);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(backgroundColor);

        JPanel panel = new JPanel(null);
        panel.setBounds(20,20,740,520);
        panel.setBackground(panelColor);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(buttonColor),
                "Book Management",
                0, 0,
                new Font("Arial", Font.BOLD, 16),
                buttonColor
        ));
        add(panel);

        // ===== Labels & Fields =====
        JLabel lblTitle = new JLabel("Title:");
        lblTitle.setBounds(20,30,80,25);
        panel.add(lblTitle);

        txtTitle = new JTextField();
        txtTitle.setBounds(100,30,200,25);
        panel.add(txtTitle);

        JLabel lblAuthor = new JLabel("Author:");
        lblAuthor.setBounds(20,70,80,25);
        panel.add(lblAuthor);

        txtAuthor = new JTextField();
        txtAuthor.setBounds(100,70,200,25);
        panel.add(txtAuthor);

        JLabel lblCategory = new JLabel("Category:");
        lblCategory.setBounds(20,110,80,25);
        panel.add(lblCategory);

        txtCategory = new JTextField();
        txtCategory.setBounds(100,110,200,25);
        panel.add(txtCategory);

        JLabel lblQuantity = new JLabel("Quantity:");
        lblQuantity.setBounds(20,150,80,25);
        panel.add(lblQuantity);

        txtQuantity = new JTextField();
        txtQuantity.setBounds(100,150,200,25);
        panel.add(txtQuantity);

        // ===== Buttons =====
        btnAdd = new JButton("Add");
        btnAdd.setBounds(350,30,120,35);
        panel.add(btnAdd);

        btnUpdate = new JButton("Update");
        btnUpdate.setBounds(350,80,120,35);
        panel.add(btnUpdate);

        btnDelete = new JButton("Delete");
        btnDelete.setBounds(350,130,120,35);
        panel.add(btnDelete);

        btnLogout = new JButton("Logout");
        btnLogout.setBounds(580,460,120,35);
        panel.add(btnLogout);

        styleButton(btnAdd);
        styleButton(btnUpdate);
        styleButton(btnDelete);
        styleButton(btnLogout);

        // ===== Table =====
        model = new DefaultTableModel();
        model.setColumnIdentifiers(new String[]{"ID","Title","Author","Category","Quantity"});
        tableBooks = new JTable(model);
        styleTable(tableBooks);

        JScrollPane scroll = new JScrollPane(tableBooks);
        scroll.setBounds(20,210,700,230);
        panel.add(scroll);

        loadBooks();

        // ===== Table Click =====
        tableBooks.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = tableBooks.getSelectedRow();
                selectedBookId = Integer.parseInt(model.getValueAt(row, 0).toString());
                txtTitle.setText(model.getValueAt(row, 1).toString());
                txtAuthor.setText(model.getValueAt(row, 2).toString());
                txtCategory.setText(model.getValueAt(row, 3).toString());
                txtQuantity.setText(model.getValueAt(row, 4).toString());
            }
        });

        // ===== Button Actions =====
        btnAdd.addActionListener(e -> addBook());
        btnUpdate.addActionListener(e -> updateBook());
        btnDelete.addActionListener(e -> deleteBook());
        btnLogout.addActionListener(e -> logout());
    }

    // ===== Button Styling =====
    private void styleButton(JButton button){
        button.setBackground(buttonColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 14));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt){
                button.setBackground(buttonHover);
            }
            public void mouseExited(MouseEvent evt){
                button.setBackground(buttonColor);
            }
        });
    }

    // ===== Table Styling =====
    private void styleTable(JTable table){
        table.setRowHeight(25);
        table.getTableHeader().setBackground(buttonColor);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
    }

    // ===== Database Methods =====
    private void loadBooks() {
        model.setRowCount(0);
        try(Connection conn = DBConnection.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM books")) {

            while(rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("category"),
                        rs.getInt("quantity")
                });
            }
        } catch(Exception ex) {
            ex.printStackTrace();
        }
    }

    private void addBook() {
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO books(title,author,category,quantity) VALUES(?,?,?,?)"
            );
            ps.setString(1,txtTitle.getText());
            ps.setString(2,txtAuthor.getText());
            ps.setString(3,txtCategory.getText());
            ps.setInt(4,Integer.parseInt(txtQuantity.getText()));
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this,"Book added successfully!");
            loadBooks();
            clearFields();
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage());
        }
    }

    private void updateBook() {
        if(selectedBookId==-1){
            JOptionPane.showMessageDialog(this,"Select a book first!");
            return;
        }
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE books SET title=?, author=?, category=?, quantity=? WHERE book_id=?"
            );
            ps.setString(1,txtTitle.getText());
            ps.setString(2,txtAuthor.getText());
            ps.setString(3,txtCategory.getText());
            ps.setInt(4,Integer.parseInt(txtQuantity.getText()));
            ps.setInt(5,selectedBookId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this,"Book updated!");
            loadBooks();
            clearFields();
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage());
        }
    }

    private void deleteBook() {
        if(selectedBookId==-1){
            JOptionPane.showMessageDialog(this,"Select a book first!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,"Are you sure to delete?","Confirm",
                JOptionPane.YES_NO_OPTION);

        if(confirm!=JOptionPane.YES_OPTION) return;

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM books WHERE book_id=?"
            );
            ps.setInt(1,selectedBookId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this,"Book deleted!");
            loadBooks();
            clearFields();
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage());
        }
    }

    private void clearFields(){
        txtTitle.setText("");
        txtAuthor.setText("");
        txtCategory.setText("");
        txtQuantity.setText("");
        selectedBookId = -1;
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION
        );
        if(confirm == JOptionPane.YES_OPTION){
            this.dispose();
            new LoginForm().setVisible(true);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibrarianDashboard().setVisible(true));
    }
}