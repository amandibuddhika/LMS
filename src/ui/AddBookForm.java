package ui;

import javax.swing.*;
import java.sql.*;

public class AddBookForm extends JFrame {

    private JTextField txtTitle, txtAuthor, txtCategory, txtQuantity;
    private JButton btnSave;

    // DB CONFIG
    private final String URL = "jdbc:mysql://localhost:3306/library_db"; // change DB name
    private final String USER = "root"; // change username
    private final String PASS = "";     // change password

    public AddBookForm() {

        setTitle("Add Book");
        setSize(400, 350);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel lblTitle = new JLabel("Title:");
        lblTitle.setBounds(40, 30, 100, 25);
        add(lblTitle);

        txtTitle = new JTextField();
        txtTitle.setBounds(150, 30, 180, 25);
        add(txtTitle);

        JLabel lblAuthor = new JLabel("Author:");
        lblAuthor.setBounds(40, 70, 100, 25);
        add(lblAuthor);

        txtAuthor = new JTextField();
        txtAuthor.setBounds(150, 70, 180, 25);
        add(txtAuthor);

        JLabel lblCategory = new JLabel("Category:");
        lblCategory.setBounds(40, 110, 100, 25);
        add(lblCategory);

        txtCategory = new JTextField();
        txtCategory.setBounds(150, 110, 180, 25);
        add(txtCategory);

        JLabel lblQuantity = new JLabel("Quantity:");
        lblQuantity.setBounds(40, 150, 100, 25);
        add(lblQuantity);

        txtQuantity = new JTextField();
        txtQuantity.setBounds(150, 150, 180, 25);
        add(txtQuantity);

        btnSave = new JButton("Save");
        btnSave.setBounds(130, 210, 120, 35);
        add(btnSave);

        // 🔥 BUTTON ACTION
        btnSave.addActionListener(e -> saveBook());

        setVisible(true);
    }

    private void saveBook() {
        String title = txtTitle.getText().trim();
        String author = txtAuthor.getText().trim();
        String category = txtCategory.getText().trim();
        String quantityStr = txtQuantity.getText().trim();

        // ===== Validation =====
        if(title.isEmpty() || author.isEmpty() || category.isEmpty() || quantityStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!");
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityStr);
            if(quantity < 0) {
                JOptionPane.showMessageDialog(this, "Quantity cannot be negative!");
                return;
            }
        } catch(NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be a valid number!");
            return;
        }

        // ===== Insert into DB =====
        try(Connection conn = DriverManager.getConnection(URL, USER, PASS);
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO books(title,author,category,quantity) VALUES(?,?,?,?)"
            )) {

            ps.setString(1, title);
            ps.setString(2, author);
            ps.setString(3, category);
            ps.setInt(4, quantity);

            int rows = ps.executeUpdate();
            if(rows > 0) {
                JOptionPane.showMessageDialog(this, "Book Saved Successfully!");
                txtTitle.setText("");
                txtAuthor.setText("");
                txtCategory.setText("");
                txtQuantity.setText("");
            }

        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saving book: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AddBookForm::new);
    }
}