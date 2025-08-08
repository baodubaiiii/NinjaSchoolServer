package com.nsoz.server;

import com.nsoz.db.jdbc.DbManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AddItemPanel extends JFrame {
    private JTextField idField;
    private JTextField itemIDField;
    private JTextField lockField;
    private JTextField storeField;
    private JTextField coinField;
    private JTextField goldField;
    private JTextField yenField;
    private JTextField sysField;
    private JTextField expireField;
    private JTextField optionsField;
    private StoreDataPanel storeDataPanel;

    public AddItemPanel(StoreDataPanel storeDataPanel) {
        this.storeDataPanel = storeDataPanel;

        setTitle("Add Item to Store");
        setSize(400, 400);
        setLayout(new GridLayout(11, 2));

        // ID
        add(new JLabel("ID:"));
        idField = new JTextField();
        add(idField);

        // Item ID
        add(new JLabel("Item ID:"));
        itemIDField = new JTextField();
        add(itemIDField);
        
        // Sys
        add(new JLabel("Sys:"));
        sysField = new JTextField();
        add(sysField);

        // Store type
        add(new JLabel("Type(Goosho để 14)"));
        storeField = new JTextField();
        add(storeField);

        // Lock
        add(new JLabel("Lock (true/false):"));
        lockField = new JTextField();
        add(lockField);

        // Coin
        add(new JLabel("Coin:"));
        coinField = new JTextField();
        add(coinField);

        // Gold
        add(new JLabel("Gold:"));
        goldField = new JTextField();
        add(goldField);

        // Yen
        add(new JLabel("Yen:"));
        yenField = new JTextField();
        add(yenField);

        // Expire
        add(new JLabel("Expire:"));
        expireField = new JTextField();
        add(expireField);

        // Options
        add(new JLabel("Options (JSON):"));
        optionsField = new JTextField();
        add(optionsField);

        // Add button
        JButton addButton = new JButton("Add Item");
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addItemToDatabase();
            }
        });
        add(addButton);

        // Empty placeholder to align the button
        add(new JLabel(""));

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void addItemToDatabase() {
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement pstmt = conn.prepareStatement(
                     "INSERT INTO store_data (id, item_id, sys , store, `lock` , coin, gold, yen, expire, options) " +
                             "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {

            pstmt.setInt(1, Integer.parseInt(idField.getText()));
            pstmt.setInt(2, Integer.parseInt(itemIDField.getText()));
            pstmt.setByte(3, Byte.parseByte(sysField.getText()));
            pstmt.setInt(4, Integer.parseInt(storeField.getText()));
            pstmt.setBoolean(5, Boolean.parseBoolean(lockField.getText()));
            pstmt.setInt(6, Integer.parseInt(coinField.getText()));
            pstmt.setInt(7, Integer.parseInt(goldField.getText()));
            pstmt.setInt(8, Integer.parseInt(yenField.getText()));
            pstmt.setLong(9, Long.parseLong(expireField.getText()));
            pstmt.setString(10, optionsField.getText());

            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Item added successfully!");

            // Refresh StoreDataPanel after adding new item
            storeDataPanel.loadDataFromDatabase();
            dispose();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding item: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AddItemPanel(null));
    }
}
