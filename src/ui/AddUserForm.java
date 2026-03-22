package ui;

import javax.swing.*;
import java.sql.*;

public class AddUserForm extends JFrame {

    private JTextField txtUsername, txtEmail, txtContact;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRole;
    private JButton btnSave;

    // DB CONFIG — change if needed
    private final String URL = "jdbc:mysql://localhost:3306/library_db";
    private final String USER = "root";
    private final String PASS = "";

    public AddUserForm() {
        setTitle("Add User");
        setSize(400, 350);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel lblUsername = new JLabel("Username:");
        lblUsername.setBounds(40, 30, 100, 25);
        add(lblUsername);

        txtUsername = new JTextField();
        txtUsername.setBounds(150, 30, 180, 25);
        add(txtUsername);

        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setBounds(40, 70, 100, 25);
        add(lblEmail);

        txtEmail = new JTextField();
        txtEmail.setBounds(150, 70, 180, 25);
        add(txtEmail);

        JLabel lblContact = new JLabel("Contact:");
        lblContact.setBounds(40, 110, 100, 25);
        add(lblContact);

        txtContact = new JTextField();
        txtContact.setBounds(150, 110, 180, 25);
        add(txtContact);

        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setBounds(40, 150, 100, 25);
        add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(150, 150, 180, 25);
        add(txtPassword);

        JLabel lblRole = new JLabel("Role:");
        lblRole.setBounds(40, 190, 100, 25);
        add(lblRole);

        cmbRole = new JComboBox<>(new String[]{"Admin", "Member"});
        cmbRole.setBounds(150, 190, 180, 25);
        add(cmbRole);

        btnSave = new JButton("Save");
        btnSave.setBounds(130, 240, 120, 35);
        add(btnSave);

        btnSave.addActionListener(e -> saveUser());

        setVisible(true);
    }

    private void saveUser() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String email = txtEmail.getText().trim();
        String contact = txtContact.getText().trim();
        String role = cmbRole.getSelectedItem().toString().equals("Admin") ? "admin" : "member";

        // ===== Validation =====
        if(username.isEmpty() || password.isEmpty()){
            JOptionPane.showMessageDialog(this, "Username and Password are required!");
            return;
        }

        try(Connection conn = DriverManager.getConnection(URL, USER, PASS)) {

            // Check duplicate username
            String checkSql = "SELECT COUNT(*) FROM users WHERE username = ?";
            try(PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, username);
                ResultSet rs = checkStmt.executeQuery();
                if(rs.next() && rs.getInt(1) > 0) {
                    JOptionPane.showMessageDialog(this, "Username already exists!");
                    return;
                }
            }

            // Insert new user
            String insertSql = "INSERT INTO users(username,email,contact,password,role) VALUES(?,?,?,?,?)";
            try(PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setString(1, username);
                ps.setString(2, email.isEmpty() ? null : email);
                ps.setString(3, contact.isEmpty() ? null : contact);
                ps.setString(4, password);
                ps.setString(5, role);

                int rows = ps.executeUpdate();
                if(rows > 0){
                    JOptionPane.showMessageDialog(this, "User added successfully!");
                    clearFields();
                }
            }

        } catch(Exception e){
            JOptionPane.showMessageDialog(this, "Error adding user: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void clearFields() {
        txtUsername.setText("");
        txtPassword.setText("");
        txtEmail.setText("");
        txtContact.setText("");
        cmbRole.setSelectedIndex(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AddUserForm::new);
    }
}