package com.nsoz.server;

import com.nsoz.model.Char;
import com.nsoz.model.Pet;
import javax.swing.*;
import java.awt.event.ActionEvent;
import static com.nsoz.server.JFrameSendItem.checkNumber;

public class JFrameSendGoiBot extends JFrame {

    private javax.swing.JTextField idItem;
    private javax.swing.JTextField name;
    private javax.swing.JTextField displayName; // Thêm trường nhập tên hiển thị
    private javax.swing.JTextField head; // Trường nhập đầu
    private javax.swing.JTextField bodyPet; // Trường nhập thân
    private javax.swing.JTextField legPet; // Trường nhập chân
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3; // Nhãn cho tên hiển thị
    private javax.swing.JLabel jLabel4; // Nhãn cho đầu
    private javax.swing.JLabel jLabel5; // Nhãn cho thân
    private javax.swing.JLabel jLabel6; // Nhãn cho chân
    private javax.swing.JButton xacnhan;
    private javax.swing.JButton huongDan;
    private JFrame controlPanel;

    public JFrameSendGoiBot() {
        initComponents();
    }

    private void initComponents() {
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel(); // Khởi tạo nhãn cho tên hiển thị
        jLabel4 = new javax.swing.JLabel(); // Khởi tạo nhãn cho đầu
        jLabel5 = new javax.swing.JLabel(); // Khởi tạo nhãn cho thân
        jLabel6 = new javax.swing.JLabel(); // Khởi tạo nhãn cho chân
        idItem = new javax.swing.JTextField();
        name = new javax.swing.JTextField();
        displayName = new javax.swing.JTextField(); // Khởi tạo trường nhập tên hiển thị
        head = new javax.swing.JTextField(); // Khởi tạo trường nhập đầu
        bodyPet = new javax.swing.JTextField(); // Khởi tạo trường nhập thân
        legPet = new javax.swing.JTextField(); // Khởi tạo trường nhập chân
        xacnhan = new javax.swing.JButton();
        huongDan = new javax.swing.JButton();

        idItem.setText("0");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Buff Item Bẩn");

        jLabel1.setText("Tên nv");
        jLabel2.setText("Nhập ID(xem hướng dẫn)");
        jLabel3.setText("Tên hiển thị bot"); // Đặt tên cho nhãn tên hiển thị
        jLabel4.setText("Đầu");
        jLabel5.setText("Thân");
        jLabel6.setText("Chân");

        xacnhan.setText("Xác nhận");
        xacnhan.addActionListener(this::xacnhanActionPerformed);

        huongDan.setText("Xem hướng dẫn");
        huongDan.addActionListener(this::huongDanActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addGap(30, 30, 30)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel1)
                                        .addComponent(jLabel2)
                                        .addComponent(jLabel3) // Thêm nhãn tên hiển thị
                                        .addComponent(jLabel4) // Thêm nhãn đầu
                                        .addComponent(jLabel5) // Thêm nhãn thân
                                        .addComponent(jLabel6)) // Thêm nhãn chân
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(idItem)
                                        .addComponent(name, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                                        .addComponent(displayName)
                                        .addComponent(head)
                                        .addComponent(bodyPet)
                                        .addComponent(legPet)) // Thêm các trường nhập
                                .addContainerGap(30, Short.MAX_VALUE))
                        .addGroup(layout.createSequentialGroup()
                                .addGap(90, 90, 90)
                                .addComponent(xacnhan)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(huongDan)
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addGap(30, 30, 30)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel1)
                                        .addComponent(name, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel2)
                                        .addComponent(idItem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel3)
                                        .addComponent(displayName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel4)
                                        .addComponent(head, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel5)
                                        .addComponent(bodyPet, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel6)
                                        .addComponent(legPet, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)) // Thêm các trường nhập
                                .addGap(30, 30, 30)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(xacnhan)
                                        .addComponent(huongDan))
                                .addContainerGap(30, Short.MAX_VALUE))
        );

        pack();
    }

    private void xacnhanActionPerformed(ActionEvent evt) {
        if (name.getText().equals("") || idItem.getText().equals("") || head.getText().equals("") || bodyPet.getText().equals("") || legPet.getText().equals("")) {
            JOptionPane.showMessageDialog(rootPane, "Vui lòng nhập đủ các trường!");
        } else {
            Char p = Char.findCharByName(name.getText());
            System.out.println(p);
            if (p != null) {
                if (!checkNumber(idItem.getText())) {
                    JOptionPane.showMessageDialog(rootPane, "Sai định dạng!");
                    return;
                }
                if (Integer.parseInt(idItem.getText()) == 0) {
                    JOptionPane.showMessageDialog(rootPane, "Không nhập gì lấy cặc mà buff");
                }
                if (Integer.parseInt(idItem.getText()) == 1) {
                    if (p.pet == null) {
                        p.pet = new Pet(p, 50000, displayName.getText(), 
                                Short.parseShort(head.getText()), 
                                Short.parseShort(bodyPet.getText()), 
                                Short.parseShort(legPet.getText()));
                        p.pet.setDefault();
                        p.pet.create();
                        p.zone.join(p.pet);
                    }
                }

                if (Integer.parseInt(idItem.getText()) == 1) {
                    if (p.pet == null || p.pets.size() < 10) { 
                        Pet newPet = new Pet(p, 50000, displayName.getText(), 
                                Short.parseShort(head.getText()), 
                                Short.parseShort(bodyPet.getText()), 
                                Short.parseShort(legPet.getText()));
                        newPet.setDefault();
                        p.pet.create();
                        p.pets.add(newPet); 
                        p.zone.join(newPet); 
                    } else {
                        System.out.println("Một nhân vật chỉ có thể tạo tối đa 10 bot.");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(rootPane, "Người này không tồn tại hoặc không online!");
            }
        }
    }

    private void huongDanActionPerformed(ActionEvent evt) {
        openControlPanel();
    }

    private void openControlPanel() {
        if (controlPanel == null) {
            controlPanel = new JFrame("Hướng Dẫn");
            javax.swing.JLabel ghiChuLabel = new javax.swing.JLabel(""
                    + "<html>Nhập 1 nhận HKL có skill Hỏa Kích maxoption <br>"
                    + "<br>Nhập 2 nhận HKL có skill Cường Thân maxoption <br>"
                    + "<br>Nhập 3 nhận HKL có skill Hộ Thể maxoption <br>"
                    + "<br>Nhập 4 là nhận bot Quái vật maxoption <br>"
                    + "<br>Nhập 5 là nhận bot Quái vật maxoption <br></html>");
            controlPanel.getContentPane().add(ghiChuLabel);
            controlPanel.setSize(200, 300);
            controlPanel.setVisible(true);
        }
    }

    public static void run() {
        java.awt.EventQueue.invokeLater(() -> new JFrameSendGoiBot().setVisible(true));
    }
}
