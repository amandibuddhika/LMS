package ui;

import javax.swing.*;
import java.awt.*;

public class ManageUsersForm extends JFrame {

    public ManageUsersForm() {

        setTitle("Manage Users");
        setSize(400, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel label = new JLabel("User Management Section", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 16));

        add(label);

        setVisible(true);
    }
}/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

