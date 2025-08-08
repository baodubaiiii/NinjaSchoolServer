package com.nsoz.server;

import com.nsoz.model.Char;
import java.awt.event.ActionEvent;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

public class thuhoixu extends JFrame {
    
    private javax.swing.JTextField name;
    private javax.swing.JTextField yen;
    private javax.swing.JTextField xu;
    private javax.swing.JTextField luong;
    private javax.swing.JButton xacnhan;
    
    public thuhoixu() {
        initComponents();
    }
    
    private void initComponents() {
        JLabel jLabel1 = new JLabel("Tên Nhân Vật");
        JLabel jLabel4 = new JLabel("Yên");
        JLabel jLabel5 = new JLabel("Xu");
        JLabel jLabel6 = new JLabel("Lượng");
        
        name = new javax.swing.JTextField();
        yen = new javax.swing.JTextField("0");
        xu = new javax.swing.JTextField("0");
        luong = new javax.swing.JTextField("0");
        xacnhan = new javax.swing.JButton("Xác nhận");
        
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Thu Hồi Yên Xu Lượng");

        xacnhan.addActionListener(this::xacnhanActionPerformed);
        
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(jLabel4)
                    .addComponent(jLabel5)
                    .addComponent(jLabel6))
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(name)
                    .addComponent(yen)
                    .addComponent(xu)
                    .addComponent(luong, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(30, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(110, 110, 110)
                .addComponent(xacnhan)
                .addGap(110, 110, 110))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(name, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(yen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(xu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(luong, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6))
                .addGap(30, 30, 30)
                .addComponent(xacnhan)
                .addGap(20, 20, 20))
        );

        pack();
    }
    
    private void xacnhanActionPerformed(ActionEvent evt) {
        if (name.getText().isEmpty() || yen.getText().isEmpty() || xu.getText().isEmpty() || luong.getText().isEmpty()) {
            JOptionPane.showMessageDialog(rootPane, "Vui lòng nhập đủ các trường!");
        } else {
            Char chars = Char.findCharByName(name.getText());
            if (chars != null) {
                if (!checkNumber(yen.getText()) || !checkNumber(xu.getText()) || !checkNumber(luong.getText())) {
                    JOptionPane.showMessageDialog(rootPane, "Sai định dạng!");
                    return;
                }
                long yenValue = Long.parseLong(yen.getText());
                long xuValue = Long.parseLong(xu.getText());
                int luongValue = Integer.parseInt(luong.getText());
                if (yenValue > 0 && chars.getYen() < yenValue) {
                    JOptionPane.showMessageDialog(rootPane, "Nhân Vật Không đủ Yên để thu hồi!");
                    return;
                }
                if (xuValue > 0 && chars.getCoin() < xuValue) {
                    JOptionPane.showMessageDialog(rootPane, "Nhân Vật Không đủ Xu để thu hồi!");
                    return;
                }
                if (luongValue > 0 && chars.getGold() < luongValue) {
                    JOptionPane.showMessageDialog(rootPane, "Nhân Vật Không đủ Lượng để thu hồi!");
                    return;
                }
                if (yenValue > 0) chars.addYen(-yenValue);
                if (xuValue > 0) chars.addCoin(-xuValue);
                if (luongValue > 0) chars.addGold(-luongValue);

                NumberFormat formatter = NumberFormat.getInstance(Locale.GERMANY); 
                
                StringBuilder message = new StringBuilder("Bạn vừa bị thu hồi: ");
                boolean hasData = false;

                if (yenValue > 0) {
                    message.append(formatter.format(yenValue)).append(" Yên");
                    hasData = true;
                }
                if (xuValue > 0) {
                    if (hasData) message.append(", ");
                    message.append(formatter.format(xuValue)).append(" Xu");
                    hasData = true;
                }
                if (luongValue > 0) {
                    if (hasData) message.append(", ");
                    message.append(formatter.format(luongValue)).append(" Lượng");
                    hasData = true;
                }

                if (hasData) {
                    chars.service.serverDialog(message.toString() + ".");
                }

                JOptionPane.showMessageDialog(rootPane, "Thu hồi thành công từ " + name.getText());
            } else {
                JOptionPane.showMessageDialog(rootPane, "Người này không tồn tại hoặc không online!");
            }
        }
    }

    public static boolean checkNumber(String str) {
        return str.matches("[0-9]+");
    }
    
    public static void run() {
        java.awt.EventQueue.invokeLater(() -> new thuhoixu().setVisible(true));
    }
}