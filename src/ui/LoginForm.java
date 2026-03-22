package ui;

import db.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginForm extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    public LoginForm() {
        setTitle("Library Management System - Login");
        setSize(420, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(240, 248, 255));

        // ----- Rounded Panel -----
        RoundedPanel panel = new RoundedPanel(20, new Color(255, 255, 255, 240));
        panel.setBounds(30, 40, 350, 200);
        panel.setLayout(null);
        add(panel);

        // Header Label
        JLabel lblTitle = new JLabel("Library Management Login");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(new Color(0, 51, 102));
        lblTitle.setBounds(30, 10, 300, 30);
        panel.add(lblTitle);

        // Username Label
        JLabel lblUsername = new JLabel("Username:");
        lblUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblUsername.setBounds(30, 60, 100, 25);
        panel.add(lblUsername);

        // Username Field
        txtUsername = new JTextField();
        txtUsername.setBounds(130, 60, 180, 28);
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(txtUsername);

        // Username Icon
        JLabel userIcon = new JLabel(new ImageIcon("icons/user.png"));
        userIcon.setBounds(320, 60, 25, 25);
        panel.add(userIcon);

        // Password Label
        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblPassword.setBounds(30, 100, 100, 25);
        panel.add(lblPassword);

        // Password Field
        txtPassword = new JPasswordField();
        txtPassword.setBounds(130, 100, 180, 28);
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setEchoChar('•');
        panel.add(txtPassword);

        // Password Icon
        JLabel passIcon = new JLabel(new ImageIcon("icons/lock.png"));
        passIcon.setBounds(320, 100, 25, 25);
        panel.add(passIcon);

        // Login Button
        btnLogin = new JButton("Login");
        btnLogin.setBounds(130, 140, 120, 35);
        btnLogin.setBackground(new Color(0, 102, 204));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        btnLogin.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnLogin.setBackground(new Color(0, 153, 255));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnLogin.setBackground(new Color(0, 102, 204));
            }
        });

        panel.add(btnLogin);
        btnLogin.addActionListener(e -> login());
    }

    private void login() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if(username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter both username and password");
            return;
        }

        try {
            Connection conn = DBConnection.getConnection();
            if(conn == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed!");
                return;
            }

            String sql = "SELECT * FROM users WHERE username=? AND password=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if(rs.next()) {
                String role = rs.getString("role").toLowerCase();
                JOptionPane.showMessageDialog(this, "Login successful! Role: " + role);

                switch(role) {
                    case "admin":
                        new AdminDashboard().setVisible(true);
                        break;
                    case "librarian":
                        new LibrarianDashboard().setVisible(true);
                        break;
                    case "member":
                        new MemberDashboard().setVisible(true);
                        break;
                    default:
                        JOptionPane.showMessageDialog(this, "Unknown role: " + role);
                        return;
                }

                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password");
            }

        } catch(Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}

// ----- Rounded Panel Class -----
class RoundedPanel extends JPanel {
    private Color backgroundColor;
    private int cornerRadius = 15;

    public RoundedPanel(int radius, Color bgColor) {
        super();
        cornerRadius = radius;
        backgroundColor = bgColor;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Dimension arcs = new Dimension(cornerRadius, cornerRadius);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(backgroundColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), arcs.width, arcs.height);
    }
}