package com.nsoz.server;

import com.nsoz.clan.Clan;
import com.nsoz.db.jdbc.DbManager;
import com.nsoz.item.Item;
import com.nsoz.item.ItemFactory;
import com.nsoz.model.Char;
import com.nsoz.model.RandomItem;
import com.nsoz.stall.StallManager;
import com.nsoz.store.StoreManager;
import com.nsoz.util.Log;
import com.nsoz.util.NinjaUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;


public class NinjaSchool {
    private Frame frame;
    public static boolean isStop = false;
    private static Thread mainThread;
    private static volatile boolean isRunning = true;
    private static boolean isHeadless;
    private Scanner scanner = new Scanner(System.in);
    
    public NinjaSchool() {
        isHeadless = GraphicsEnvironment.isHeadless();
        
        if (!isHeadless) {
            initializeGUI();
        } else {
            initializeHeadless();
        }
    }

    private void initializeGUI() {
        try {
            frame = new Frame("Quản lý");
            final Font font = new Font("Segoe UI", Font.PLAIN, 12);

            InputStream inputStream = getClass().getClassLoader().getResourceAsStream("icon.png");
            if (inputStream != null) {
                byte[] data = new byte[inputStream.available()];
                inputStream.read(data);
                ImageIcon icon = new ImageIcon(data);
                frame.setIconImage(icon.getImage());
            }
            
            frame.setSize(300, 800);
            frame.setBackground(Color.BLACK);
            frame.setResizable(false);
            frame.addWindowListener(new WindowAdapter() {
                public void windowClosing(WindowEvent e) {
                    shutdownServer();
                }
            });
            Button[] buttons = createButtons(font);
            for (Button btn : buttons) {
                frame.add(btn);
            }

            frame.setLocation(32, 32);
            frame.setLayout(null);
            frame.setVisible(true);
        } catch (Exception e) {
            Log.error("Lỗi tạo trình Quản lý GUI!", e);
        }
    }

    private Button[] createButtons(Font font) {
        Button[] buttons = new Button[17];
        String[][] buttonConfigs = {
            {"Bảo trì", "maintain", "60"},
            {"Lưu Shinwa", "saveShinwa", "110"},
            {"Lưu dữ liệu gia tộc", "saveClan", "160"},
            {"Lưu dữ liệu người chơi", "saveUser", "210"},
            {"Làm mới bảng xếp hạng", "refreshTop", "260"},
            {"Khởi động lại Database", "restartDB", "310"},
            {"Thêm Item GooSho", "Thêm Item GooSho", "360"},
            {"Load Item Rơi", "Load Item Rơi", "400"},
            {"Gửi Đồ", "sendItem", "440"},
            {"Load GooSho", "Load GooSho", "480"},
            {"Xem Users", "Xem Users", "520"},
            {"Khóa Acc", "Khóa Acc", "560"},
            {"Thông Tin Server", "Thông Tin Server", "600"},
            {"Thu Hồi Item", "Thu Hồi Item", "640"},
            {"Thông Báo", "Thông Báo", "680"},
            {"Sửa EXP Up", "Sửa EXP Up", "720"},
            {"Thu Hồi, Xu, Lượng", "Thu Hồi, Xu, Lượng", "760"}
        };
        for (int i = 0; i < buttons.length; i++) {
            Button btn = new Button(buttonConfigs[i][0]);
            btn.setFont(font);
            btn.setBounds(30, Integer.parseInt(buttonConfigs[i][2]), 240, 30);
            btn.setActionCommand(buttonConfigs[i][1]);
            btn.addActionListener(this::handleAction);
            buttons[i] = btn;
        }

        return buttons;
    }

    private void initializeHeadless() {
        mainThread = new Thread(() -> {
            while (isRunning) {
                try {
                    byte[] buffer = new byte[1024];
                    int read = System.in.read(buffer);
                    if (read > 0) {
                        String command = new String(buffer, 0, read).trim();
                        processCommand(command);
                    }
                    Thread.sleep(100);
                } catch (Exception e) {
                    Log.error("Error reading command", e);
                }
            }
        });
        mainThread.setName("CommandListener");
        mainThread.start();
    }

    private void processCommand(String command) {
        switch (command.toLowerCase()) {
            case "maintain":
            case "bao tri":
                maintainAction();
                break;
            case "save shinwa":
            case "luu shinwa":
                saveShinwaAction();
                break;
            case "save clan":
            case "luu clan":
                saveClanAction();
                break;
            case "save user":
            case "luu user":
                saveUserAction();
                break;
            case "refresh top":
            case "refresh bxh":
                refreshTopAction();
                break;
            case "restart db":
                restartDBAction();
                break;
            case "stop":
            case "exit":
                shutdownServer();
                break;
            case "gui do":
            case "send item":
                sendItemCommand();
            case "load goosho":
                StoreManager.getInstance().Reload();
                Log.info("Đã tải lại GooSho");
                break;
            case "help":
                showHelp();
                break;
            default:
                Log.info("Unknown command. Type 'help' for available commands.");
                break;
        }
    }

    private void handleAction(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "maintain":
                maintainAction();
                break;
            case "saveShinwa":
                saveShinwaAction();
                break;
            case "saveClan":
                saveClanAction();
                break;
            case "saveUser":
                saveUserAction();
                break;
            case "refreshTop":
                refreshTopAction();
                break;
            case "restartDB":
                restartDBAction();
                break;
            case "sendItem":
                JFrameSendItem.run();
                break;
            case "Thêm Item GooSho":
                new StoreDataPanel();
                break;
            case "Load Item Rơi":
                RandomItem.updateRandomItemData();
                break;
            case "Load GooSho":
                StoreManager.getInstance().Reload();
                break;
            case "Xem Users":
                OnlinePlayersFrame.display();
                break;
            case "Khóa Acc":
                JFrameBan.run();
                break;
            case "Thông Tin Server":
                showServerInfo();
                break;
            case "Thu Hồi Item":
                JFrameItemDele.run();
                break;
            case "Thông Báo":
                ThongBao();
                break;
            case "Sửa EXP Up":
                ExpUp();
                break;
            case "Thu Hồi, Xu, Lượng":
                thuhoixu.run();
                break;

        }
    }

    public static void main(String[] args) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            saveShinwaAction();
            saveClanAction();
            saveUserAction();
            refreshTopAction();
            if (Server.start) {
                Log.info("Đóng máy chủ.");
                Server.stop();
            }
        }));

        if (!Config.getInstance().load()) {
            Log.error("Vui long kiem tra lai cau hinh!");
            return;
        }

        if (!DbManager.getInstance().start()) {
            return;
        }

        if (NinjaUtils.availablePort(Config.getInstance().getPort())) {
            if (!Server.init()) {
                Log.error("Khởi tạo thất bại!");
                return;
            }
            new NinjaSchool();
            Server.start();
        } else {
            Log.error("Port " + Config.getInstance().getPort() + " đã được sử dụng!");
        }
    }

    public static void saveShinwaAction() {
        if (Server.start) {
            Log.info("Lưu Shinwa");
            StallManager.getInstance().save();
            Log.info("Lưu xong");
        } else {
            Log.info("Máy chủ chưa bật");
        }
    }

    public static void maintainAction() {
        if (Server.start) {
            if (!isStop) {
                new Thread(() -> {
                    try {
                        Server.maintance();
                        System.exit(0);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }).start();
            }
        } else {
            Log.info("Máy chủ chưa bật.");
        }
    }

    public static void saveClanAction() {
        Log.info("Lưu dữ liệu gia tộc.");
        Clan.getClanDAO().reload(); 
        List<Clan> clans = Clan.getClanDAO().getAll();
        synchronized (clans) {
            for (Clan clan : clans) {
                Clan.getClanDAO().update(clan);
            }
        }
        Log.info("Lưu xong");
    }

    public static void refreshTopAction() {
        List<Char> chars = ServerManager.getChars();
        for (Char _char : chars) {
            _char.saveData();
        }
        //Log.info("Làm mới bảng xếp hạng");
        Ranked.refresh();
        RankedClass.refresh();
    }

    public static void saveUserAction() {
        Log.info("Lưu dữ liệu người chơi");
        List<Char> chars = ServerManager.getChars();
        for (Char _char : chars) {
            try {
                if (_char != null && !_char.isCleaned) {
                    _char.saveData();
                    if (_char.clone != null && !_char.clone.isCleaned) {
                        _char.clone.saveData();
                    }
                    if (_char.user != null && !_char.user.isCleaned) {
                        _char.user.saveData();
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        Log.info("Lưu xong");
    }

    public static void restartDBAction() {
        Log.info("Bắt đầu khởi động lại!");
        DbManager.getInstance().shutdown();
        DbManager.getInstance().start();
        Log.info("Khởi động xong!");
    }

    private void shutdownServer() {
        isRunning = false;
        if (frame != null) {
            frame.dispose();
        }
        if (Server.start) {
            Log.info("Đóng máy chủ.");
            Server.saveAll();
            try {
                Thread.sleep(2000);
            } catch (InterruptedException ex) {
                Log.error("Error while stopping server", ex);
            }
            Server.stop();
        }
        System.exit(0);
    }

    public static void ThongBao() {
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement stmt = conn.prepareStatement("SELECT `key`, `value` FROM `web_settings` WHERE `key` IN ('thong_bao')");
             ResultSet resultSet = stmt.executeQuery()) {
            if (resultSet.next()) {
                String value = resultSet.getString("value");
                GlobalService.getInstance().showAlert("Hệ thống", value);
                // Nếu đang ở GUI, hiển thị dialog thông báo:
                if (!GraphicsEnvironment.isHeadless()) {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(null, "Đã gửi thông báo", "Thông Báo", JOptionPane.INFORMATION_MESSAGE);
                    });
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            if (!GraphicsEnvironment.isHeadless()) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(null, "Lỗi gửi thông báo: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                });
            }
        }
    }

    public static void ExpUp() {
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement pstmt = conn.prepareStatement("SELECT `value` FROM `web_settings` WHERE `key` = 'exp_server'");
             ResultSet resultSet = pstmt.executeQuery()) {
            if (resultSet.next()) {
                int currentExp = resultSet.getInt("value");
                SwingUtilities.invokeLater(() -> new ExpEditForm(currentExp));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            if (!GraphicsEnvironment.isHeadless()) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(null, "Lỗi truy vấn EXP: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                });
            }
        }
    }

    public void showServerInfo() {
        long total = Runtime.getRuntime().totalMemory();
        long free = Runtime.getRuntime().freeMemory();
        long used = total - free;
        double mb = 1024 * 1024;
        StringBuilder sb = new StringBuilder();
        sb.append("- Số người đang online: ").append(ServerManager.getNumberOnline()).append("\n");
        sb.append("- Memory usage (JVM): ")
          .append(String.format("%.1f/%.1f MB (%d%%)", used / mb, total / mb, (used * 100 / total)));
        JOptionPane.showMessageDialog(null, sb.toString(), "Thông Tin", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void sendItemCommand() {
        try {
            System.out.print("Nhập tên nhân vật: ");
            String charName = scanner.nextLine().trim();
            if (charName.isEmpty()) {
                System.out.println("Tên không được để trống!");
                return;
            }
            System.out.print("Nhập ID Item (số): ");
            String idStr = scanner.nextLine().trim();
            System.out.print("Nhập Số lượng (số): ");
            String quantityStr = scanner.nextLine().trim();
            System.out.print("Nhập Lock (true/false): ");
            String lockStr = scanner.nextLine().trim();
            System.out.print("Nhập Xu (số): ");
            String xuStr = scanner.nextLine().trim();
            System.out.print("Nhập Lượng (số): ");
            String luongStr = scanner.nextLine().trim();
            System.out.print("Nhập Yên (số): ");
            String yenStr = scanner.nextLine().trim();

            if (idStr.isEmpty() || quantityStr.isEmpty() || lockStr.isEmpty() ||
                xuStr.isEmpty() || luongStr.isEmpty() || yenStr.isEmpty()) {
                System.out.println("Vui lòng nhập đủ các trường!");
                return;
            }

            if (!checkNumber(idStr) || !checkNumber(quantityStr) ||
                !checkNumber(xuStr) || !checkNumber(luongStr) || !checkNumber(yenStr) ||
                (!lockStr.equals("true") && !lockStr.equals("false"))) {
                System.out.println("Sai định dạng dữ liệu!");
                return;
            }

            Char c = Char.findCharByName(charName);
            if (c == null) {
                System.out.println("Người này không tồn tại hoặc không online!");
                return;
            }
            
            int idItem = Integer.parseInt(idStr);
            if (idItem > 0) {
                Item item = ItemFactory.getInstance().newItem(idItem);
                item.isLock = lockStr.equals("true");
                item.setQuantity(Integer.parseInt(quantityStr));
                c.addItemToBag(item);
            }
            c.addCoin(Long.parseLong(xuStr));
            c.addGold(Integer.parseInt(luongStr));
            c.addYen(Long.parseLong(yenStr));
            
            System.out.println("Đã gửi đồ cho " + charName + " thành công!");
        } catch (Exception e) {
            Log.error("Lỗi khi xử lý gửi đồ", e);
            System.out.println("Có lỗi xảy ra trong quá trình gửi đồ!");
        }
    }

    public static boolean checkNumber(String str) {
        return str.matches("[0-9]+");
    }
     
    private void showHelp() {
        Log.info("╔════════════════════════════════════════════╗");
        Log.info("║              DANH SÁCH LỆNH                ║");
        Log.info("╠════════════════════════════════════════════╣");
        Log.info("║ maintain/bao tri    : Bảo trì máy chủ      ║");
        Log.info("║ save shinwa/luu shinwa: Lưu dữ liệu Shinwa ║");
        Log.info("║ save clan/luu clan  : Lưu dữ liệu gia tộc  ║");
        Log.info("║ save user/luu user  : Lưu dữ liệu người    ║");
        Log.info("║ refresh top/bxh     : Làm mới bảng xếp hạng║");
        Log.info("║ restart db          : Khởi động lại DB     ║");
        Log.info("║ load goosho         : Tải lại GooSho       ║");
        Log.info("║ thong bao           : Gửi thông báo        ║");
        Log.info("║ gui do/send item    : Gửi đồ (thông qua console)  ║");
        Log.info("║ stop/exit           : Dừng máy chủ         ║");
        Log.info("║ help                : Hiện danh sách lệnh  ║");
        Log.info("╚════════════════════════════════════════════╝");
    }
}
