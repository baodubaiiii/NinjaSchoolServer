package com.nsoz.server;

import com.nsoz.constants.SQLStatement;
import com.nsoz.db.jdbc.DbManager;
import com.nsoz.model.User;
import com.nsoz.util.Log;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import com.nsoz.model.InputDialog;
import com.nsoz.model.Char;
import java.sql.SQLException;

/**
 *
 * @author mrQuy
 */
public class JFrameBan extends JFrame{
    
  private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JTextField name;
    private javax.swing.JButton xacnhan;

    public JFrameBan() {
        initComponents();
    }

    private void initComponents() {
        jLabel1 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();

        name = new javax.swing.JTextField();
        xacnhan = new javax.swing.JButton();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        setTitle("Ban ACC");
        jLabel1.setText("Tên");
        jLabel7.setText("Ban Acc");
        jLabel7.setToolTipText("");
        xacnhan.setText("Xác nhận");

        xacnhan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                xacnhanActionPerformed(evt);
            }
            private void xacnhanActionPerformed(ActionEvent evt) {
                if (name.getText().equals("")) {
                    JOptionPane.showMessageDialog(rootPane, "Vui lòng nhập đủ các trường!");
                    return;
                }
                System.out.println("" + name.getText());

                //[QUY]-ban acc
                banAcc(name.getText());
            }
        });


        // Set the preferred size for the JTextField
        name.setPreferredSize(new java.awt.Dimension(200, 30)); // Adjust the dimensions as needed

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addGap(26, 26, 26)
                                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(name, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addContainerGap(27, Short.MAX_VALUE))
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(xacnhan)
                                .addGap(110, 110, 110))
        );
        layout.setVerticalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel1)
                                        .addComponent(name, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(xacnhan)
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pack();
    }

    public static void run() {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new JFrameBan().setVisible(true);
            }
        });
    }

    private void banAcc(String accName) {
        int userId;
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement stmt = conn.prepareStatement(
                     SQLStatement.SELECT_PLAYER_BY_NAME,
                     ResultSet.TYPE_SCROLL_SENSITIVE,
                     ResultSet.CONCUR_READ_ONLY)) {

            stmt.setString(1, accName);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    userId = rs.getInt("user_id");
                } else {
                    JOptionPane.showMessageDialog(rootPane, "Không tìm thấy thông tin user");
                    return;
                }
            }

            // Cập nhật activated và status cho user tương ứng
            try (PreparedStatement stmt2 = conn.prepareStatement(SQLStatement.UPDATE_USERS_STATUS)) {
                stmt2.setInt(1, 1); // cập nhật giá trị activated (sửa thành x1)
                stmt2.setInt(2, 1); // cập nhật giá trị status (sửa thành x1)
                stmt2.setInt(3, userId);
                stmt2.executeUpdate();
            }

            // Thực hiện logout cho user sau khi cập nhật
            logoutSession(userId);

        } catch (SQLException ex) {
            Log.error("[banAcc] ex ", ex);
            JOptionPane.showMessageDialog(rootPane, "Có lỗi trong quá trình xử lý");
        }
    }


    private void logoutSession(int id) {
        User user = ServerManager.findUserByUserID(id);
        if (user != null && user.sltChar != null) {
            if (!user.isCleaned) {
                user.activated = 0;
                user.session.disconnect();
                JOptionPane.showMessageDialog(rootPane, "Ban Acc thành công");
            }
        }
    }
}
