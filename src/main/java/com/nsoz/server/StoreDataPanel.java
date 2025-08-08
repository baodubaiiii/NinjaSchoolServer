package com.nsoz.server;

import com.nsoz.db.jdbc.DbManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.Vector;

public class StoreDataPanel extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;

    public StoreDataPanel() {
        setTitle("Store Data");
        setSize(1000, 600); // Increased size to accommodate action buttons
        setLayout(new BorderLayout());

        String[] columnNames = {"ID", "Item ID", "sys", "store", "Lock", "Coin", "Gold", "Yen", "Expire", "Options", "Actions"};
        tableModel = new DefaultTableModel(columnNames, 0);
        table = new JTable(tableModel) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 10; // Make only the Actions column editable
            }
        };
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Add button
        JButton addButton = new JButton("Add Item");
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new AddItemPanel(StoreDataPanel.this);
            }
        });
        add(addButton, BorderLayout.SOUTH);

        loadDataFromDatabase();

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void loadDataFromDatabase() {
        tableModel.setRowCount(0); 
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM store_data");
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int itemID = rs.getInt("item_id");
                byte sys = rs.getByte("sys");
                int store = rs.getInt("store");
                boolean lock = rs.getBoolean("lock");
                int coin = rs.getInt("coin");
                int gold = rs.getInt("gold");
                int yen = rs.getInt("yen");
                long expire = rs.getLong("expire");
                String options = rs.getString("options");

                // Create action buttons
                JButton editButton = new JButton("Edit");
                editButton.addActionListener(e -> new EditItemPanel(StoreDataPanel.this, id));

                JButton deleteButton = new JButton("Delete");
                deleteButton.addActionListener(e -> {
                    int confirm = JOptionPane.showConfirmDialog(
                            StoreDataPanel.this,
                            "Bạn có chắc chắn muốn xóa mục này không?",
                             "Xác nhận xóa",
                            JOptionPane.YES_NO_OPTION
                    );
                    if (confirm == JOptionPane.YES_OPTION) {
                        deleteItem(id);
                    }
                });

                // Add the row data
                Object[] row = {id, itemID, sys, store, lock, coin, gold, yen, expire, options, editButton, deleteButton};
                tableModel.addRow(row);
            }

            // Set up action buttons column
            table.getColumnModel().getColumn(10).setCellRenderer(new ButtonRenderer());
            table.getColumnModel().getColumn(10).setCellEditor(new ButtonEditor(new JCheckBox()));

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    private void deleteItem(int id) {
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM store_data WHERE id = ?")) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Item deleted successfully!");
            loadDataFromDatabase();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting item: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StoreDataPanel());
    }
}

class ButtonRenderer extends JButton implements TableCellRenderer {

    public ButtonRenderer() {
        setOpaque(true);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        if (value instanceof JButton) {
            JButton button = (JButton) value;
            return button;
        }
        return this;
    }
}

class ButtonEditor extends DefaultCellEditor {

    private JButton button;
    private String label;
    private boolean isPushed;

    public ButtonEditor(JCheckBox checkBox) {
        super(checkBox);
        button = new JButton();
        button.setOpaque(true);
        button.addActionListener(e -> fireEditingStopped());
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        if (value instanceof JButton) {
            button = (JButton) value;
        }
        isPushed = true;
        return button;
    }

    @Override
    public Object getCellEditorValue() {
        if (isPushed) {
            // Implement logic if needed
        }
        isPushed = false;
        return button;
    }

    @Override
    public boolean stopCellEditing() {
        isPushed = false;
        return super.stopCellEditing();
    }

    @Override
    protected void fireEditingStopped() {
        super.fireEditingStopped();
    }
}
