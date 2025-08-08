package com.nsoz.api;

import com.nsoz.constants.ConstTime;
import com.nsoz.constants.SQLStatement;
import com.nsoz.db.jdbc.DbManager;
import com.nsoz.item.ItemFactory;
import com.nsoz.model.Char;
import com.nsoz.model.User;
import com.nsoz.server.ServerManager;
import com.nsoz.util.NinjaUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import com.nsoz.item.Item;
import com.nsoz.server.Config;
import com.nsoz.server.LeakAwareConnection;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONException;
import org.json.simple.parser.JSONParser;

public class Ex implements Runnable {
    private static final int PORT = 5500;
    private static final String VALID_KEY = "ditmemay";

    private final ExecutorService threadPool = Executors.newCachedThreadPool();
    private static final ConcurrentHashMap<Integer, Integer> pendingRewardsMap = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, PendingReward> pendingRewardsItem = new ConcurrentHashMap<>();

    @Override
    public void run() {
        loadAPI();
        loadAPIItem();
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                try {
                    Socket socket = serverSocket.accept();
                    threadPool.submit(() -> handleClient(socket));
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void loadAPI() {
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement stmt = conn.prepareStatement("SELECT user_id, amount FROM pending_rewards");
             ResultSet red = stmt.executeQuery()) {

            while (red.next()) {
                int userId = red.getInt("user_id");
                int amount = red.getInt("amount");
                pendingRewardsMap.put(userId, amount);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadAPIItem() {
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement stmt = conn.prepareStatement("SELECT name, item, yen, xu, luong FROM pending_item");
             ResultSet resultSet = stmt.executeQuery()) {
            while (resultSet.next()) {
                String name = resultSet.getString("name");
                String itemData = resultSet.getString("item");
                int yen = resultSet.getInt("yen");
                int xu = resultSet.getInt("xu");
                int luong = resultSet.getInt("luong");

                try {
                    JSONArray itemsArray = new JSONArray(itemData);
                    PendingReward reward = new PendingReward(itemsArray, xu, yen, luong);
                    pendingRewardsItem.put(name, reward);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void saveItem(String item, String name) {
        executeUpdate("INSERT INTO pending_item (name, item) VALUES (?, ?)", name, item);
    }
    
    private static void removeItem(String name) {
        executeUpdate("DELETE FROM `pending_item` WHERE `name` = ?", name);
    }

    public void saveExchange(int userId, int amount) {
        String query = "INSERT INTO pending_rewards (user_id, amount) VALUES (?, ?) " +
                       "ON DUPLICATE KEY UPDATE amount = amount + ?";
        try {
            try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
                 PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setInt(1, userId);
                stmt.setInt(2, amount);
                stmt.setInt(3, amount);
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void removeExchange(int userId) {
        executeUpdate("DELETE FROM `pending_rewards` WHERE `user_id` = ?", String.valueOf(userId));
    }
    
    private static void executeUpdate(String query, String... params) {
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement stmt = conn.prepareStatement(query)) {
            for (int i = 0; i < params.length; i++) {
                stmt.setString(i + 1, params[i]);
            }
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void handleClient(Socket socket) {
        try (InputStream input = socket.getInputStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(input))) {
            String message;
            while ((message = reader.readLine()) != null) {
                processMessage(message);
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void processMessage(String message) {
        if (!message.trim().startsWith("{") && !message.trim().startsWith("[")) {
            return;
        }
        try {
            JSONObject jsonObject = new JSONObject(message);

            String position = jsonObject.optString("position", "");
            int userId = jsonObject.optInt("userId", -1);
            String name_web = jsonObject.optString("name_web", "");
            int amount = jsonObject.optInt("amount", 0);
            int xu = jsonObject.optInt("xu", 0);
            int yen = jsonObject.optInt("yen", 0);
            String name = jsonObject.optString("name", "");
            String key = jsonObject.optString("key", "");
            JSONArray idItemsArray = jsonObject.optJSONArray("idItem");
            System.out.println("Client: " + jsonObject);
            if (!VALID_KEY.equals(key)) {
                System.out.println("Invalid key");
                return;
            }
            switch (position) {
                case "exchange" -> addGold(amount, userId);
                case "AddItem" -> addItem(idItemsArray, name, xu, yen, amount);
                default -> System.out.println("Unknown position: " + position);
            }
        } catch (Exception e) {
            System.out.println("Error processing message: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void addGold(int amount, int userId) {
        User user = ServerManager.findUserByUserID(userId);
        if (user != null) {
            user.addGold(amount);
            user.service.serverDialog("Đổi thành công: " + amount + " lượng.");
        } else {
            pendingRewardsMap.merge(userId, amount, Integer::sum);
            saveExchange(userId, amount);
        }
    }
    
    public static void onUserLogin(int userId) {
        Integer totalAmount = pendingRewardsMap.remove(userId);
        if (totalAmount != null) {
            User user = ServerManager.findUserByUserID(userId);
            if (user != null) {
                user.addGold(totalAmount);
                user.service.serverDialog("Đổi thành công: " + totalAmount + " lượng.");
                removeExchange(userId);
            }
        }
    }

    private void addItem(JSONArray idItemsArray, String name, int xu, int yen, int luong) {
        final Char player = ServerManager.findCharByName(name);
        if (player != null) {
            int gold = luong;
            int coin = xu;
            int emptySlots = player.getSlotNull();
            if (emptySlots <= 0) {
                player.getService().serverDialog("Bạn không đủ chỗ trống trong hành trang.");
                return;
            }
            StringBuilder sb = new StringBuilder();
            sb.append("Chúc mừng, Bạn Nhận Được").append("\n\n");

            if (gold > 0) {
                player.addGold(gold);
                sb.append(String.format("- %s lượng", NinjaUtils.getCurrency(gold))).append("\n");
            }
            if (yen > 0) {
                player.addYen(yen);
                sb.append(String.format("- %s yên", NinjaUtils.getCurrency(yen))).append("\n");
            }
            if (coin > 0) {
                player.addCoin(coin);
                sb.append(String.format("- %s xu", NinjaUtils.getCurrency(coin))).append("\n");
            }
            if (idItemsArray != null && idItemsArray.length() > 0) {
                for (int i = 0; i < idItemsArray.length(); i++) {
                    JSONObject itemObject = idItemsArray.optJSONObject(i);
                    if (itemObject != null) {
                        int itemId = itemObject.optInt("id");
                        int quantity = itemObject.optInt("quantity", 1);
                        int expire = itemObject.optInt("expire", -1);
                        Item nameItem = ItemFactory.getInstance().newItem(itemId);
                        if (nameItem != null) {
                            nameItem.isLock = false;
                            nameItem.setQuantity(quantity);
                            if (expire != -1) {
                                nameItem.expire = ConstTime.Expire(expire);
                            } else {
                                nameItem.expire = -1;
                            }  
                            player.addItemToBag(nameItem);
                            sb.append(String.format("- x%s %s", NinjaUtils.getCurrency(nameItem.getQuantity()), nameItem.template.name)).append("\n");
                        }
                    }
                }
            }
            player.getService().showAlert("Nhận", sb.toString());
        } else {
            PendingReward reward = new PendingReward(idItemsArray, xu, yen, luong);
            PendingReward mergedReward = pendingRewardsItem.merge(name, reward, PendingReward::merge);
            saveItem(mergedReward.idItemsArray.toString(), name);
        }
    }

    public static void onUserLoginItem(String name) {
        PendingReward pendingReward = pendingRewardsItem.remove(name);
        if (pendingReward != null) {
            final Char player = ServerManager.findCharByName(name);
            if (player != null) {
                int gold = pendingReward.luong;
                int coin = pendingReward.xu;
                int emptySlots = player.getSlotNull();
                if (emptySlots <= 0) {
                    player.getService().serverDialog("Bạn không đủ chỗ trống trong hành trang.");
                    return;
                }
                StringBuilder sb = new StringBuilder();
                sb.append("Chúc mừng, Bạn Nhận Được").append("\n\n");

                if (gold > 0) {
                    player.addGold(gold);
                    sb.append(String.format("- %s lượng", NinjaUtils.getCurrency(gold))).append("\n");
                }
                if (pendingReward.yen > 0) {
                    player.addYen(pendingReward.yen);
                    sb.append(String.format("- %s yên", NinjaUtils.getCurrency(pendingReward.yen))).append("\n");
                }
                if (coin > 0) {
                    player.addCoin(coin);
                    sb.append(String.format("- %s xu", NinjaUtils.getCurrency(coin))).append("\n");
                }
                if (pendingReward.idItemsArray != null && pendingReward.idItemsArray.length() > 0) {
                    for (int i = 0; i < pendingReward.idItemsArray.length(); i++) {
                        JSONObject itemObject = pendingReward.idItemsArray.optJSONObject(i);
                        if (itemObject != null) {
                            int itemId = itemObject.optInt("id");
                            int quantity = itemObject.optInt("quantity", 1);
                            int expire = itemObject.optInt("expire", -1);
                            boolean isLock = itemObject.optBoolean("isLock", false);
                            Item nameItem = ItemFactory.getInstance().newItem(itemId);
                            if (nameItem != null) {
                                nameItem.isLock = isLock;
                                nameItem.setQuantity(quantity);
                                if (expire != -1) {
                                    nameItem.expire = ConstTime.Expire(expire);
                                } else {
                                    nameItem.expire = -1;
                                }  
                                player.addItemToBag(nameItem);
                                sb.append(String.format("- x%s %s", NinjaUtils.getCurrency(nameItem.getQuantity()), nameItem.template.name)).append("\n");
                            }
                        }
                    }
                }
                removeItem(name);
                player.getService().showAlert("Nhận", sb.toString());
            }
        }
    }
    
    private static class PendingReward {
        JSONArray idItemsArray;
        int xu;
        int yen;
        int luong;
        PendingReward(JSONArray idItemsArray, int xu, int yen, int luong) {
            this.idItemsArray = idItemsArray;
            this.xu = xu;
            this.yen = yen;
            this.luong = luong;
        }
        static PendingReward merge(PendingReward a, PendingReward b) {
            JSONArray mergedItems = new JSONArray();
            if (a.idItemsArray != null) {
                for (int i = 0; i < a.idItemsArray.length(); i++) {
                    mergedItems.put(a.idItemsArray.optJSONObject(i));
                }
            }
            if (b.idItemsArray != null) {
                for (int i = 0; i < b.idItemsArray.length(); i++) {
                    mergedItems.put(b.idItemsArray.optJSONObject(i));
                }
            }
            return new PendingReward(mergedItems, a.xu + b.xu, a.yen + b.yen, a.luong + b.luong);
        }
    }
}