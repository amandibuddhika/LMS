package ui;

import db.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ReturnBookForm extends JFrame {

    JTextField recordIdField;

    public ReturnBookForm() {
        setTitle("Return Book");
        setSize(300, 150);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(2, 2, 10, 10));

        add(new JLabel("Borrow Record ID:"));
        recordIdField = new JTextField();
        add(recordIdField);

        JButton returnBtn = new JButton("Return Book");
        add(returnBtn);

        returnBtn.addActionListener(e -> returnBook());

        setVisible(true);
    }

    private void returnBook() {
        try {
            int recordId = Integer.parseInt(recordIdField.getText());

            Connection conn = DBConnection.getConnection();

            // Check if record exists and status borrowed
            String checkSql = "SELECT book_id, status FROM borrow_records WHERE id = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, recordId);
            ResultSet rs = checkStmt.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(this, "Record not found!");
                return;
            }

            String status = rs.getString("status");
            if (!status.equals("borrowed")) {
                JOptionPane.showMessageDialog(this, "Book already returned.");
                return;
            }

            int bookId = rs.getInt("book_id");

            // Update return_date and status
            String updateSql = "UPDATE borrow_records SET return_date = CURDATE(), status = 'returned' WHERE id = ?";
            PreparedStatement updateStmt = conn.prepareStatement(updateSql);
            updateStmt.setInt(1, recordId);
            updateStmt.executeUpdate();

            // Increase book quantity
            String updateBookSql = "UPDATE books SET quantity = quantity + 1 WHERE id = ?";
            PreparedStatement updateBookStmt = conn.prepareStatement(updateBookSql);
            updateBookStmt.setInt(1, bookId);
            updateBookStmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Book returned successfully!");

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error returning book.");
        }
    }
}/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

