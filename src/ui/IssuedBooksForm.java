package ui;

import javax.swing.*;
import java.awt.*;

public class IssuedBooksForm extends JFrame {

    public IssuedBooksForm() {

        setTitle("My Issued Books");
        setSize(500, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        String[] columns = {"Book Title", "Issue Date", "Return Date"};
        String[][] data = {
                {"Java Basics", "2026-02-01", "2026-02-10"},
                {"Database Design", "2026-02-05", "2026-02-15"}
        };

        JTable table = new JTable(data, columns);
        JScrollPane scrollPane = new JScrollPane(table);

        add(scrollPane, BorderLayout.CENTER);

        setVisible(true);
    }
}