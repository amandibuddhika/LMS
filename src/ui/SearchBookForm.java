package ui;

import db.DBConnection;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class SearchBookForm extends JFrame {

    JTable table;
    DefaultTableModel model;

    public SearchBookForm() {

        setTitle("View Books");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        model = new DefaultTableModel();
        model.setColumnIdentifiers(new String[]{"ID", "Title", "Author", "Price"});

        table = new JTable(model);
        loadBooks();

        JScrollPane scrollPane = new JScrollPane(table);

        JButton deleteBtn = new JButton("Delete");
        JButton updateBtn = new JButton("Update");

        JPanel panel = new JPanel();
        panel.add(updateBtn);
        panel.add(deleteBtn);

        add(scrollPane, BorderLayout.CENTER);
        add(panel, BorderLayout.SOUTH);

        // DELETE
        deleteBtn.addActionListener(e -> deleteBook());

        // UPDATE
        updateBtn.addActionListener(e -> updateBook());

        setVisible(true);
    }

    private void loadBooks() {
        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM books");

            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getDouble("price")
                });
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void deleteBook() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        int id = (int) model.getValueAt(row, 0);

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement pst = con.prepareStatement("DELETE FROM books WHERE id=?");
            pst.setInt(1, id);
            pst.executeUpdate();
            con.close();

            loadBooks();
            JOptionPane.showMessageDialog(this, "Book Deleted!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateBook() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        int id = (int) model.getValueAt(row, 0);
        String title = JOptionPane.showInputDialog("Enter new title:");
        String author = JOptionPane.showInputDialog("Enter new author:");

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement pst = con.prepareStatement(
                    "UPDATE books SET title=?, author=? WHERE id=?");
            pst.setString(1, title);
            pst.setString(2, author);
            pst.setInt(3, id);

            pst.executeUpdate();
            con.close();

            loadBooks();
            JOptionPane.showMessageDialog(this, "Book Updated!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}