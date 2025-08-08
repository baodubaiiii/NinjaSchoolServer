package com.nsoz.server;

import com.nsoz.db.jdbc.DbManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EditItemPanel extends JFrame {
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
    private int itemId;
    private StoreDataPanel storeDataPanel;

    public EditItemPanel(StoreDataPanel storeDataPanel, int itemId) {
        this.storeDataPanel = storeDataPanel;
        this.itemId = itemId;

        setTitle("Edit Item");
        setSize(400, 400);
        setLayout(new GridLayout(11, 2));
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM store_data WHERE id = ?")) {

            pstmt.setInt(1, itemId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                idField = new JTextField(String.valueOf(rs.getInt("id")));
                itemIDField = new JTextField(String.valueOf(rs.getInt("item_id")));
                sysField = new JTextField(String.valueOf(rs.getByte("sys")));
                storeField = new JTextField(String.valueOf(rs.getInt("store")));
                lockField = new JTextField(String.valueOf(rs.getBoolean("lock")));
                coinField = new JTextField(String.valueOf(rs.getInt("coin")));
                goldField = new JTextField(String.valueOf(rs.getInt("gold")));
                yenField = new JTextField(String.valueOf(rs.getInt("yen")));
                expireField = new JTextField(String.valueOf(rs.getLong("expire")));
                optionsField = new JTextField(rs.getString("options"));
            } else {
                JOptionPane.showMessageDialog(this, "Item not found!");
                dispose();
                return;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading item data: " + e.getMessage());
            dispose();
            return;
        }

        // ID
        add(new JLabel("ID:"));
        add(idField);

        // Item ID
        add(new JLabel("Item ID:"));
        add(itemIDField);
        
        // Sys
        add(new JLabel("Sys:"));
        add(sysField);

        // Store type
        add(new JLabel("Type:"));
        add(storeField);

        // Lock
        add(new JLabel("Lock (true/false):"));
        add(lockField);

        // Coin
        add(new JLabel("Coin:"));
        add(coinField);

        // Gold
        add(new JLabel("Gold:"));
        add(goldField);

        // Yen
        add(new JLabel("Yen:"));
        add(yenField);

        // Expire
        add(new JLabel("Expire:"));
        add(expireField);

        // Options
        add(new JLabel("Options (JSON):"));
        add(optionsField);

        // Update button
        JButton updateButton = new JButton("Update Item");
        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateItemInDatabase();
            }
        });
        add(updateButton);

        // Empty placeholder to align the button
        add(new JLabel(""));

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void updateItemInDatabase() {
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement pstmt = conn.prepareStatement(
                     "UPDATE store_data SET item_id = ?, sys = ?, store = ?, `lock` = ?, coin = ?, gold = ?, yen = ?, expire = ?, options = ? WHERE id = ?")) {

            pstmt.setInt(1, Integer.parseInt(itemIDField.getText()));
            pstmt.setByte(2, Byte.parseByte(sysField.getText()));
            pstmt.setInt(3, Integer.parseInt(storeField.getText()));
            pstmt.setBoolean(4, Boolean.parseBoolean(lockField.getText()));
            pstmt.setInt(5, Integer.parseInt(coinField.getText()));
            pstmt.setInt(6, Integer.parseInt(goldField.getText()));
            pstmt.setInt(7, Integer.parseInt(yenField.getText()));
            pstmt.setLong(8, Long.parseLong(expireField.getText()));
            pstmt.setString(9, optionsField.getText());
            pstmt.setInt(10, itemId);

            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Item updated successfully!");
            storeDataPanel.loadDataFromDatabase();
            dispose();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating item: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EditItemPanel(null, 0));
    }
}
