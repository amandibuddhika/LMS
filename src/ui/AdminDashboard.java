package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AdminDashboard extends JFrame {

    private final Color backgroundColor = new Color(28, 37, 65);
    private final Color panelColor = new Color(240, 244, 255);
    private final Color buttonColor = new Color(0, 102, 204);

    // ===== BOOKS =====
    private JTextField txtTitle, txtAuthor, txtCategory, txtQuantity, txtSearchBook;
    private JTable tableBooks;
    private DefaultTableModel modelBooks;
    private int selectedBookId = -1;

    // ===== USERS =====
    private JTextField txtUsername, txtEmail, txtContact;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRole;
    private JTable tableUsers;
    private DefaultTableModel modelUsers;
    private int selectedUserId = -1;

    // ===== DB CONFIG =====
    private final String URL = "jdbc:mysql://localhost:3306/library_db";
    private final String USER = "root";
    private final String PASS = "";

    public AdminDashboard() {
        setTitle("Admin Dashboard - Library Management");
        setSize(950, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(backgroundColor);
        setLayout(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBounds(10, 10, 910, 520);
        add(tabbedPane);

        // ================= BOOK PANEL =================
        JPanel panelBooks = new JPanel(null);
        panelBooks.setBackground(panelColor);
        tabbedPane.add("Books", panelBooks);

        JLabel lblTitle = new JLabel("Title:");
        lblTitle.setBounds(20,30,100,25);
        panelBooks.add(lblTitle);
        txtTitle = new JTextField();
        txtTitle.setBounds(120,30,200,25);
        panelBooks.add(txtTitle);

        JLabel lblAuthor = new JLabel("Author:");
        lblAuthor.setBounds(20,70,100,25);
        panelBooks.add(lblAuthor);
        txtAuthor = new JTextField();
        txtAuthor.setBounds(120,70,200,25);
        panelBooks.add(txtAuthor);

        JLabel lblCategory = new JLabel("Category:");
        lblCategory.setBounds(20,110,100,25);
        panelBooks.add(lblCategory);
        txtCategory = new JTextField();
        txtCategory.setBounds(120,110,200,25);
        panelBooks.add(txtCategory);

        JLabel lblQuantity = new JLabel("Quantity:");
        lblQuantity.setBounds(20,150,100,25);
        panelBooks.add(lblQuantity);
        txtQuantity = new JTextField();
        txtQuantity.setBounds(120,150,200,25);
        panelBooks.add(txtQuantity);

        JButton btnAddBook = new JButton("Add");
        btnAddBook.setBounds(350,30,110,35);
        panelBooks.add(btnAddBook);

        JButton btnUpdateBook = new JButton("Update");
        btnUpdateBook.setBounds(350,80,110,35);
        panelBooks.add(btnUpdateBook);

        JButton btnDeleteBook = new JButton("Delete");
        btnDeleteBook.setBounds(350,130,110,35);
        panelBooks.add(btnDeleteBook);

        styleButton(btnAddBook);
        styleButton(btnUpdateBook);
        styleButton(btnDeleteBook);

        // ===== Search =====
        txtSearchBook = new JTextField();
        txtSearchBook.setBounds(20,190,200,25);
        panelBooks.add(txtSearchBook);

        JButton btnSearchBook = new JButton("Search");
        btnSearchBook.setBounds(230,190,100,25);
        panelBooks.add(btnSearchBook);
        styleButton(btnSearchBook);

        modelBooks = new DefaultTableModel();
        modelBooks.setColumnIdentifiers(new String[]{"ID","Title","Author","Category","Quantity"});
        tableBooks = new JTable(modelBooks);
        JScrollPane scrollBooks = new JScrollPane(tableBooks);
        scrollBooks.setBounds(20,220,880,280);
        panelBooks.add(scrollBooks);

        loadBooks();
        showLowStockBooks(); // display all low-stock books in one message

        tableBooks.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt){
                int row = tableBooks.getSelectedRow();
                selectedBookId = Integer.parseInt(modelBooks.getValueAt(row,0).toString());
                txtTitle.setText(modelBooks.getValueAt(row,1).toString());
                txtAuthor.setText(modelBooks.getValueAt(row,2).toString());
                txtCategory.setText(modelBooks.getValueAt(row,3).toString());
                txtQuantity.setText(modelBooks.getValueAt(row,4).toString());
            }
        });

        btnAddBook.addActionListener(e -> addBook());
        btnUpdateBook.addActionListener(e -> updateBook());
        btnDeleteBook.addActionListener(e -> deleteBook());
        btnSearchBook.addActionListener(e -> searchBooks());

        // ================= USER PANEL =================
        JPanel panelUsers = new JPanel(null);
        panelUsers.setBackground(panelColor);
        tabbedPane.add("Users", panelUsers);

        JLabel lblUsername = new JLabel("Username:");
        lblUsername.setBounds(20,30,100,25);
        panelUsers.add(lblUsername);
        txtUsername = new JTextField();
        txtUsername.setBounds(120,30,200,25);
        panelUsers.add(txtUsername);

        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setBounds(20,70,100,25);
        panelUsers.add(lblEmail);
        txtEmail = new JTextField();
        txtEmail.setBounds(120,70,200,25);
        panelUsers.add(txtEmail);

        JLabel lblContact = new JLabel("Contact:");
        lblContact.setBounds(20,110,100,25);
        panelUsers.add(lblContact);
        txtContact = new JTextField();
        txtContact.setBounds(120,110,200,25);
        panelUsers.add(txtContact);

        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setBounds(20,150,100,25);
        panelUsers.add(lblPassword);
        txtPassword = new JPasswordField();
        txtPassword.setBounds(120,150,200,25);
        panelUsers.add(txtPassword);

        JLabel lblRole = new JLabel("Role:");
        lblRole.setBounds(20,190,100,25);
        panelUsers.add(lblRole);
        cmbRole = new JComboBox<>(new String[]{"Admin","Member"});
        cmbRole.setBounds(120,190,200,25);
        panelUsers.add(cmbRole);

        JButton btnAddUser = new JButton("Add");
        btnAddUser.setBounds(350,30,110,35);
        panelUsers.add(btnAddUser);

        JButton btnUpdateUser = new JButton("Update");
        btnUpdateUser.setBounds(350,80,110,35);
        panelUsers.add(btnUpdateUser);

        JButton btnDeleteUser = new JButton("Delete");
        btnDeleteUser.setBounds(350,130,110,35);
        panelUsers.add(btnDeleteUser);

        styleButton(btnAddUser);
        styleButton(btnUpdateUser);
        styleButton(btnDeleteUser);

        modelUsers = new DefaultTableModel();
        modelUsers.setColumnIdentifiers(new String[]{"ID","Username","Email","Contact","Password","Role"});
        tableUsers = new JTable(modelUsers);
        JScrollPane scrollUsers = new JScrollPane(tableUsers);
        scrollUsers.setBounds(20,240,880,260);
        panelUsers.add(scrollUsers);

        loadUsers();

        tableUsers.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt){
                int row = tableUsers.getSelectedRow();
                selectedUserId = Integer.parseInt(modelUsers.getValueAt(row,0).toString());
                txtUsername.setText(modelUsers.getValueAt(row,1).toString());
                txtEmail.setText(modelUsers.getValueAt(row,2) != null ? modelUsers.getValueAt(row,2).toString() : "");
                txtContact.setText(modelUsers.getValueAt(row,3) != null ? modelUsers.getValueAt(row,3).toString() : "");
                String roleFromDB = modelUsers.getValueAt(row,5).toString();
                if(roleFromDB.equalsIgnoreCase("admin")) cmbRole.setSelectedItem("Admin");
                else cmbRole.setSelectedItem("Member");
            }
        });

        btnAddUser.addActionListener(e -> addUser());
        btnUpdateUser.addActionListener(e -> updateUser());
        btnDeleteUser.addActionListener(e -> deleteUser());

        // ================= LOGOUT BUTTON =================
        JButton btnLogout = new JButton("Logout");
        btnLogout.setBounds(820, 540, 100, 30);
        styleButton(btnLogout);
        getContentPane().add(btnLogout);

        btnLogout.addActionListener(e -> {
            dispose();
            new LoginForm().setVisible(true);
        });
    }

    // ================== BUTTON STYLING ==================
    private void styleButton(JButton button){
        button.setBackground(buttonColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }

    // ================== DB CONNECTION ==================
    private Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // ================== BOOK METHODS ==================
    private void loadBooks(){
        modelBooks.setRowCount(0);
        try(Connection conn = getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM books")){
            while(rs.next()){
                modelBooks.addRow(new Object[]{
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("category"),
                        rs.getInt("quantity")
                });
            }
        } catch(Exception e){ e.printStackTrace(); }
    }

    private void searchBooks(){
        String keyword = txtSearchBook.getText().trim();
        modelBooks.setRowCount(0);
        try(Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM books WHERE title LIKE ? OR author LIKE ? OR category LIKE ?")) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ps.setString(3, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                modelBooks.addRow(new Object[]{
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("category"),
                        rs.getInt("quantity")
                });
            }
        } catch(Exception e){ e.printStackTrace(); }
    }

    // ================== LOW STOCK FEATURE ==================
    private void showLowStockBooks() {
        StringBuilder sb = new StringBuilder();
        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT title, quantity FROM books WHERE quantity < 5")) {

            while (rs.next()) {
                sb.append(rs.getString("title"))
                  .append(" → ")
                  .append(rs.getInt("quantity"))
                  .append(" copies\n");
            }

            if (sb.length() > 0) {
                JOptionPane.showMessageDialog(this,
                        "Low stock books:\n" + sb.toString(),
                        "Low Stock Alert",
                        JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================== BOOK CRUD (with validation) ==================
    private void addBook(){
        if(txtTitle.getText().trim().isEmpty() || txtAuthor.getText().trim().isEmpty() ||
           txtCategory.getText().trim().isEmpty() || txtQuantity.getText().trim().isEmpty()){
            JOptionPane.showMessageDialog(this,"All book fields are required!","Validation Error",JOptionPane.ERROR_MESSAGE);
            return;
        }
        int qty;
        try{
            qty = Integer.parseInt(txtQuantity.getText());
            if(qty < 1){
                JOptionPane.showMessageDialog(this,"Quantity must be at least 1!","Validation Error",JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch(NumberFormatException e){
            JOptionPane.showMessageDialog(this,"Quantity must be a number!","Validation Error",JOptionPane.ERROR_MESSAGE);
            return;
        }

        try(Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement("INSERT INTO books(title,author,category,quantity) VALUES(?,?,?,?)")){
            ps.setString(1, txtTitle.getText());
            ps.setString(2, txtAuthor.getText());
            ps.setString(3, txtCategory.getText());
            ps.setInt(4, qty);
            ps.executeUpdate();
            loadBooks();
            clearBookFields();
        } catch(Exception e){ e.printStackTrace(); }
    }

    private void updateBook(){
        if(selectedBookId == -1) return;

        if(txtTitle.getText().trim().isEmpty() || txtAuthor.getText().trim().isEmpty() ||
           txtCategory.getText().trim().isEmpty() || txtQuantity.getText().trim().isEmpty()){
            JOptionPane.showMessageDialog(this,"All book fields are required!","Validation Error",JOptionPane.ERROR_MESSAGE);
            return;
        }
        int qty;
        try{
            qty = Integer.parseInt(txtQuantity.getText());
            if(qty < 1){
                JOptionPane.showMessageDialog(this,"Quantity must be at least 1!","Validation Error",JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch(NumberFormatException e){
            JOptionPane.showMessageDialog(this,"Quantity must be a number!","Validation Error",JOptionPane.ERROR_MESSAGE);
            return;
        }

        try(Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement("UPDATE books SET title=?,author=?,category=?,quantity=? WHERE book_id=?")){
            ps.setString(1, txtTitle.getText());
            ps.setString(2, txtAuthor.getText());
            ps.setString(3, txtCategory.getText());
            ps.setInt(4, qty);
            ps.setInt(5, selectedBookId);
            ps.executeUpdate();
            loadBooks();
            clearBookFields();
            selectedBookId = -1;
        } catch(Exception e){ e.printStackTrace(); }
    }

    private void deleteBook(){
        if(selectedBookId == -1) return;
        try(Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement("DELETE FROM books WHERE book_id=?")){
            ps.setInt(1, selectedBookId);
            ps.executeUpdate();
            loadBooks();
            clearBookFields();
            selectedBookId = -1;
        } catch(Exception e){ e.printStackTrace(); }
    }

    private void clearBookFields(){
        txtTitle.setText("");
        txtAuthor.setText("");
        txtCategory.setText("");
        txtQuantity.setText("");
    }

    // ================== USER CRUD (with validation) ==================
    private void loadUsers(){
        modelUsers.setRowCount(0);
        try(Connection conn = getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM users")){
            while(rs.next()){
                modelUsers.addRow(new Object[]{
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("contact"),
                        "********",
                        rs.getString("role")
                });
            }
        } catch(Exception e){ e.printStackTrace(); }
    }

    private void addUser(){
        if(txtUsername.getText().trim().isEmpty() || txtPassword.getPassword().length < 4){
            JOptionPane.showMessageDialog(this,"Username and password required! Password must be at least 4 chars.","Validation Error",JOptionPane.ERROR_MESSAGE);
            return;
        }
        try(Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement("INSERT INTO users(username,email,contact,password,role) VALUES(?,?,?,?,?)")){
            ps.setString(1, txtUsername.getText());
            ps.setString(2, txtEmail.getText().isEmpty()? null: txtEmail.getText());
            ps.setString(3, txtContact.getText().isEmpty()? null: txtContact.getText());
            ps.setString(4, new String(txtPassword.getPassword()));
            ps.setString(5, cmbRole.getSelectedItem().toString().equals("Admin") ? "admin":"member");
            ps.executeUpdate();
            loadUsers();
            clearUserFields();
        } catch(Exception e){ e.printStackTrace(); }
    }

    private void updateUser(){
        if(selectedUserId == -1) return;
        if(txtUsername.getText().trim().isEmpty() || txtPassword.getPassword().length < 4){
            JOptionPane.showMessageDialog(this,"Username and password required! Password must be at least 4 chars.","Validation Error",JOptionPane.ERROR_MESSAGE);
            return;
        }
        try(Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement("UPDATE users SET username=?,email=?,contact=?,password=?,role=? WHERE user_id=?")){
            ps.setString(1, txtUsername.getText());
            ps.setString(2, txtEmail.getText().isEmpty()? null: txtEmail.getText());
            ps.setString(3, txtContact.getText().isEmpty()? null: txtContact.getText());
            ps.setString(4, new String(txtPassword.getPassword()));
            ps.setString(5, cmbRole.getSelectedItem().toString().equals("Admin") ? "admin":"member");
            ps.setInt(6, selectedUserId);
            ps.executeUpdate();
            loadUsers();
            clearUserFields();
            selectedUserId = -1;
        } catch(Exception e){ e.printStackTrace(); }
    }

    private void deleteUser(){
        if(selectedUserId == -1) return;
        try(Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE user_id=?")){
            ps.setInt(1, selectedUserId);
            ps.executeUpdate();
            loadUsers();
            clearUserFields();
            selectedUserId = -1;
        } catch(Exception e){ e.printStackTrace(); }
    }

    private void clearUserFields(){
        txtUsername.setText("");
        txtEmail.setText("");
        txtContact.setText("");
        txtPassword.setText("");
        cmbRole.setSelectedIndex(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminDashboard().setVisible(true));
    }
}