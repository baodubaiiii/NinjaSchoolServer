package com.nsoz.server;

import com.nsoz.db.jdbc.DbManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ExpEditForm extends JFrame {
    private int currentExp;

    public ExpEditForm(int currentExp) {
        this.currentExp = currentExp;

        // Thiết lập cửa sổ
        setTitle("Sửa EXP");
        setSize(400, 250);
        setLocationRelativeTo(null); // Căn giữa màn hình
        setResizable(false);
        setLayout(new GridBagLayout());
        getContentPane().setBackground(new Color(34, 40, 49));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Nhãn và ô văn bản cho EXP hiện tại (không chỉnh sửa được)
        JLabel currentExpLabel = new JLabel("EXP Hiện Tại:");
        currentExpLabel.setForeground(Color.WHITE);
        currentExpLabel.setFont(new Font("Arial", Font.BOLD, 14));

        JTextField currentExpField = new JTextField(String.valueOf(currentExp));
        currentExpField.setFont(new Font("Arial", Font.PLAIN, 14));
        currentExpField.setEditable(false);

        // Nhãn và ô văn bản cho EXP mới
        JLabel editExpLabel = new JLabel("Chỉnh Sửa EXP:");
        editExpLabel.setForeground(Color.WHITE);
        editExpLabel.setFont(new Font("Arial", Font.BOLD, 14));

        JTextField editExpField = new JTextField();
        editExpField.setFont(new Font("Arial", Font.PLAIN, 14));

        // Nút Lưu và Hủy
        JButton saveButton = new JButton("Lưu");
        JButton cancelButton = new JButton("Hủy");

        styleButton(saveButton);
        styleButton(cancelButton);

        // Sắp xếp các thành phần giao diện
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(currentExpLabel, gbc);

        gbc.gridx = 1;
        add(currentExpField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        add(editExpLabel, gbc);

        gbc.gridx = 1;
        add(editExpField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(34, 40, 49));
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        add(buttonPanel, gbc);

        // Xử lý sự kiện nút "Lưu"
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int newExp = Integer.parseInt(editExpField.getText());
                    // Kiểm tra giá trị không âm
                    if (newExp < 0) {
                        JOptionPane.showMessageDialog(null, "EXP phải là số không âm.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    updateExpInDatabase(newExp);
                    JOptionPane.showMessageDialog(null, "EXP đã được cập nhật thành công.", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                    dispose(); // Đóng form sau khi lưu thành công
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Vui lòng nhập một số hợp lệ.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Xử lý sự kiện nút "Hủy"
        cancelButton.addActionListener(e -> dispose());

        setVisible(true);
    }

    private void updateExpInDatabase(int newExp) {
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement pstmt = conn.prepareStatement("UPDATE `web_settings` SET `value` = ? WHERE `key` = 'exp_server'")) {

            // Kiểm tra kết nối cơ sở dữ liệu
            if (conn == null) {
                throw new SQLException("Không thể kết nối đến cơ sở dữ liệu.");
            }
            pstmt.setInt(1, newExp);
            int rowsAffected = pstmt.executeUpdate();
            // Kiểm tra xem có bản ghi nào được cập nhật không
            if (rowsAffected == 0) {
                JOptionPane.showMessageDialog(null, "Không tìm thấy bản ghi để cập nhật.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Lỗi khi cập nhật cơ sở dữ liệu: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void styleButton(JButton button) {
        button.setBackground(new Color(0, 173, 181));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(100, 40));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
}