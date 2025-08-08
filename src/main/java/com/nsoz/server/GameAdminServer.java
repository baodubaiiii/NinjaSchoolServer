package com.nsoz.server;

import java.io.*;
import java.net.*;
import com.google.gson.Gson;
import com.nsoz.clan.Clan;
import com.nsoz.db.jdbc.DbManager;
import com.nsoz.item.Item;
import com.nsoz.item.ItemFactory;
import com.nsoz.map.War;
import com.nsoz.map.world.Territory;
import com.nsoz.map.zones.MonPhai;
import com.nsoz.model.Char;
import com.nsoz.model.RandomItem;
import static com.nsoz.server.NinjaSchool.isStop;
import com.nsoz.stall.StallManager;
import com.nsoz.store.StoreManager;
import com.nsoz.util.Log;
import static com.nsoz.util.Log.log;
import java.awt.GraphicsEnvironment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;
import java.util.logging.Level;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class GameAdminServer implements Runnable {
    private static Gson gson = new Gson();
    private static final Logger logger = Logger.getLogger(GameAdminServer.class.getName());
    
    private static final String TOOL_KEY = "mySecretKey";
    
    private static String VALID_USERNAME;
    private static String VALID_PASSWORD;
    
    private static Map<String, String> authTokens = new ConcurrentHashMap<>();
    private static Map<String, String> validUsers = new ConcurrentHashMap<>();

    @Override
    public void run() {
        loadCredentialsFromDB();
        int port = 5000;
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            Log.info("Tool Admin Hoat Dong");
            while (true) {
                Socket clientSocket = serverSocket.accept();
                new Thread(() -> handleClient(clientSocket)).start();
            }
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Lỗi khi chạy server: " + e.getMessage(), e);
        }
    }
    
    private static void loadCredentialsFromDB() {
        String sql = "SELECT username, password FROM admin"; 
        
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                String username = rs.getString("username");
                String password = rs.getString("password");
                validUsers.put(username, password); 
            }
        } catch (SQLException ex) {
            logger.log(Level.SEVERE, "Lỗi khi lấy thông tin tài khoản từ CSDL: " + ex.getMessage(), ex);
        }
    }
    
    private static void handleClient(Socket socket) {
        try (
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String request = reader.readLine();
            if (request != null) {
                if (!request.trim().startsWith("{")) {
                    String error = "Dữ liệu không đúng định dạng JSON.";
                    writer.println(error);
                    logger.warning(error);
                    return;
                }
                Request req;
                try {
                    req = gson.fromJson(request, Request.class);
                } catch (Exception e) {
                    String error = "Lỗi parse JSON: " + e.getMessage();
                    writer.println(error);
                    logger.warning(error);
                    return;
                }
                if (req.data == null || req.data.toolKey == null || !req.data.toolKey.equals(TOOL_KEY)) {
                    String keyError = "Xác thực kết nối thất bại: Key không hợp lệ.";
                    writer.println(keyError);
                    logger.warning(keyError);
                    return;
                }
                if (!req.action.equals("login")) {
                    if (req.data.authKey == null || !authTokens.containsKey(req.data.authKey)) {
                        String authError = "Xác thực token thất bại.";
                        writer.println(authError);
                        logger.warning(authError);
                        return;
                    }
                }
                String response = processRequest(req);
                writer.println(response);
            }
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Lỗi xử lý client: " + e.getMessage(), e);
        } finally {
            try { 
                socket.close(); 
            } catch (IOException e) { 
                logger.log(Level.SEVERE, "Lỗi khi đóng socket: " + e.getMessage(), e);
            }
        }
    }

    
    private static String processRequest(Request req) {
        String action = req.action;
        String result;
        switch(action) {
            case "login":
                if (req.data.loginUsername != null && req.data.loginPassword != null &&
                    validUsers.containsKey(req.data.loginUsername) && validUsers.get(req.data.loginUsername).equals(req.data.loginPassword)) {
                    String newAuthKey = java.util.UUID.randomUUID().toString();
                    authTokens.put(newAuthKey, req.data.loginUsername);
                    result = "Đăng Nhập Thành Công:" + newAuthKey;
                } else {
                    result = "Đăng Nhập Thất Bại: Sai Tài Khoản Hoặc Mật Khẩu.";
                }
                break;
            case "maintain":
                maintainAction();
                result = "Bảo Trì Thành Công";
                break;
            case "saveShinwa":
                saveShinwaAction();
                result = "Lưu Dữ Liệu Shinwa Thành Công";
                break;
            case "saveClan":
                saveClanAction();
                result = "Lưu Dữ Liệu Clan Thành Công";
                break;
            case "saveUser":
                saveUserAction();
                result = "Lưu Dữ Liệu Người Chơi Thành Công";
                break;
            case "refreshTop":
                refreshTopAction();
                result = "Làm Mới Bảng Xếp Hạng Thành Công";
                break;
            case "restartDB":
                restartDBAction();
                result = "Khởi Động Lại DataBase Thành Công";
                break;
            case "sendItem":
                result = sendItemAction(req.data);
                break;
            case "loadItem":
                RandomItem.updateRandomItemData();
                result = "Load Lại Item Rơi Thành Công";
                break;
            case "loadGooSho":
                StoreManager.getInstance().Reload();
                result = "Load Lại GooSho Thành Công";
                break;
            case "ThongTin":
                result = showServerInfo();
                break;
            case "thongBao":
                ThongBao();
                result = "Đăng Thông Báo Thành Công";
                break;
            case "SuaExp":
                if (req.data != null) {
                    String username = req.data.username; 
                    int newExp = req.data.newExp;
                    updateExp(username, newExp);
                    Server.TitleServer();
                    result = "EXP của Server đã được cập nhật thành: " + newExp;
                } else {
                    result = "Dữ liệu không hợp lệ.";
                }
                break;

            case "GetExp":
                if (req.data != null) {
                    int currentExp = getCurrentExp();
                    result = (currentExp != -1) ? "EXP hiện tại là: " + currentExp
                                                : "EXP Đang Trống";
                } else {
                    result = "Dữ liệu không hợp lệ.";
                }
                break;
            case "ThuHoi":
                result = revokeItemAction(req.data);
                break;
            case "monphaistart":
                MonPhai.getInstance().startActivityNow();
                result = "Bắt Đầu Thi Đấu Môn Phái";
                break;
            case "monphaisend":
                MonPhai.getInstance().endNow();
                result = "Kết Thúc Thi Đấu Môn Phái";
                break;
            case "ctstart":
                War.startEventNow(War.TYPE_ALL_LEVEL);
                result = "Chiến Trường Bắt Đầu";
                break;
            case "bosson":
                Server.spawnAllBossesNow();
                result = "Đã Gọi Boss";
                break;
            case "ldgton":
                Territory.startEventNow();
                result = "Bắt Đầu Lãnh Địa Gia Tộc";
                break;
            default:
                result = "Hành động không hợp lệ.";
        }
        return result;
    }

    static class Request {
        String action;
        Data data;
    }
    
    static class Data {
        String toolKey;
        String authKey;
        String loginUsername;
        String loginPassword;

        String username;

        String id;        
        String quantity; 
        String lock;     
        String itemId;
        
        String xu;   // Xu
        String luong;   // Lượng
        String yen;    // Yên

        String expire;   // Ngày hết hạn (nếu có)
        String options;  // Các tuỳ chọn item
        
        int newExp;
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
    
    public static void ThongBao() {
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement stmt = conn.prepareStatement("SELECT `key`, `value` FROM `web_settings` WHERE `key` IN ('thong_bao')");
             ResultSet resultSet = stmt.executeQuery()) {
            if (resultSet.next()) {
                String value = resultSet.getString("value");
                GlobalService.getInstance().showAlert("Hệ thống", value);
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

    public static void updateExp(String username, int newExp) {
        String sql = "UPDATE `web_settings` SET `value` = ? WHERE `key` = 'exp_server'";
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, newExp);
            int rowsUpdated = pstmt.executeUpdate();

            if (rowsUpdated > 0) {
                System.out.println("EXP Server đã được cập nhật thành: " + newExp);
            } else {
                System.out.println("Không thể cập nhật EXP Server.");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    
    public static int getCurrentExp() {
        String sql = "SELECT `value` FROM `web_settings` WHERE `key` = 'exp_server'";
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("value");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return -1;
    }

    public static String showServerInfo() {
        long total = Runtime.getRuntime().totalMemory();
        long free = Runtime.getRuntime().freeMemory();
        long used = total - free;
        double mb = 1024 * 1024;
        StringBuilder sb = new StringBuilder();
        sb.append("Số người online: ").append(ServerManager.getNumberOnline()).append("\n");
        sb.append("Memory usage (JVM): ")
          .append(String.format("%.1f/%.1f MB (%d%%)", used / mb, total / mb, (used * 100 / total)));
        return sb.toString();
    }
    
    public static void saveClanAction() {
        Log.info("Lưu dữ liệu gia tộc.");
        List<Clan> clans = Clan.getClanDAO().getAll();
        synchronized (clans) {
            for (Clan clan : clans) {
                Clan.getClanDAO().update(clan);
            }
        }
        Log.info("Lưu xong");
    }

    public static void saveUserAction() {
        Log.info("Lưu dữ liệu người chơi");
        List<Char> chars = ServerManager.getChars();
        for (Char _char : chars) {
            try {
                if (_char != null && !_char.isCleaned) {
                    _char.saveData();
                    if (!_char.clone.isCleaned) {
                        _char.clone.saveData();
                    }
                    if (!_char.user.isCleaned) {
                        _char.user.saveData();
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        Log.info("Lưu xong");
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
    
    public static void refreshTopAction() {
        List<Char> chars = ServerManager.getChars();
        for (Char _char : chars) {
            _char.saveData();
        }
        //Log.info("Làm mới bảng xếp hạng");
        Ranked.refresh();
        RankedClass.refresh();
    }
    
    public static void restartDBAction() {
        Log.info("Bắt đầu khởi động lại!");
        DbManager.getInstance().shutdown();
        DbManager.getInstance().start();
        Log.info("Khởi động xong!");
    }
    
    
    private static String sendItemAction(Data data) {
        if (data.username == null || data.username.isEmpty()) {
            return "Gửi Item Thất Bại: Vui Lòng Nhập Username.";
        }

        try {
            Char c = Char.findCharByName(data.username);
            if (c == null) {
                return "Gửi Item Thất Bại: Người chơi không online.";
            }

            long xu = 0, yen = 0;
            int luong = 0;

            if (data.xu != null && !data.xu.isEmpty()) {
                xu = Long.parseLong(data.xu);
            }
            if (data.luong != null && !data.luong.isEmpty()) {
                luong = Integer.parseInt(data.luong);
            }
            if (data.yen != null && !data.yen.isEmpty()) {
                yen = Long.parseLong(data.yen);
            }

            if (data.itemId != null && data.quantity != null && !data.itemId.isEmpty() && !data.quantity.isEmpty()) {
                int idItem = Integer.parseInt(data.itemId);
                int quantity = Integer.parseInt(data.quantity);
                boolean isLocked = "true".equalsIgnoreCase(data.lock);

                if (idItem > 0 && quantity > 0) {
                    Item item = ItemFactory.getInstance().newItem(idItem);
                    item.isLock = isLocked;
                    item.setQuantity(quantity);
                    c.addItemToBag(item);
                }
            }

            c.addCoin(xu);
            c.addGold(luong);
            c.addYen(yen);
            logger.info("✅ Đã gửi thành công cho " + data.username + 
                        " | Xu: " + xu + " | Lượng: " + luong + " | Yên: " + yen);

            return "🎉 Gửi Thành Công!";
        } catch (NumberFormatException e) {
            logger.warning("❌ Lỗi định dạng số: " + e.getMessage());
            return "Gửi Thất Bại: Giá trị không hợp lệ.";
        } catch (Exception e) {
            logger.log(Level.SEVERE, "❌ Lỗi khi xử lý gửi", e);
            return "Gửi Thất Bại: Lỗi máy chủ.";
        }
    }
    
    private static String revokeItemAction(Data data) {
        if (data.username == null || data.username.isEmpty()) {
            return "Thu Hồi Thất Bại: Vui Lòng Nhập Username.";
        }
        try {
            Char c = Char.findCharByName(data.username);
            if (c == null) {
                return "Thu Hồi Thất Bại: Người chơi không online.";
            }

            long xu = 0, yen = 0;
            int luong = 0;

            if (data.xu != null && !data.xu.isEmpty()) xu = Long.parseLong(data.xu);
            if (data.luong != null && !data.luong.isEmpty()) luong = Integer.parseInt(data.luong);
            if (data.yen != null && !data.yen.isEmpty()) yen = Long.parseLong(data.yen);

            if (xu < 0) return "Thu Hồi Thất Bại: Xu không thể là số âm.";
            if (luong < 0) return "Thu Hồi Thất Bại: Lượng không thể là số âm.";
            if (yen < 0) return "Thu Hồi Thất Bại: Yên không thể là số âm.";

            if (xu > c.getCoin()) xu = c.getCoin();
            if (luong > c.getGold()) luong = (int) c.getGold();
            if (yen > c.getYen()) yen = c.getYen();

            if (xu == 0 && luong == 0 && yen == 0) {
                return "❌ Không có gì để thu hồi.";
            }

            if (xu > 0) c.addCoin(-xu);
            if (luong > 0) c.addGold(-luong);
            if (yen > 0) c.addYen(-yen);

            logger.info("✅ Đã thu hồi từ " + data.username + 
                        " | Xu: " + xu + " | Lượng: " + luong + " | Yên: " + yen);

            return "🎉 Thu Hồi Thành Công!";
        } catch (NumberFormatException e) {
            logger.warning("❌ Lỗi định dạng số: " + e.getMessage());
            return "Thu Hồi Thất Bại: Giá trị không hợp lệ.";
        } catch (Exception e) {
            logger.log(Level.SEVERE, "❌ Lỗi khi xử lý thu hồi", e);
            return "Thu Hồi Thất Bại: Lỗi máy chủ.";
        }
    }


    public static boolean checkNumber(String str) {
        return str.matches("[0-9]+");
    }
}
