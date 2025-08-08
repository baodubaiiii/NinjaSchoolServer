package com.nsoz.server;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.Vector;
import com.nsoz.server.Server;
import com.nsoz.clan.Clan;
import com.nsoz.db.jdbc.DbManager;
import com.nsoz.model.Char;
import com.nsoz.model.User;
//import static com.nsoz.server.Server.loadListVip;
import com.nsoz.util.Log;
import com.nsoz.util.NinjaUtils;
import java.sql.SQLException;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;


public class RankedClass {

    // tính bxh top
    /// t7 đen tối
    public static final String[] NAME = {
            "Top Cao Thủ", //0
            "Top Cấp Độ", //1
            "Top Gia tộc", //2
            "Top Đại Gia",//3
            "Top Nạp",//4
            "Top Đại Chiến", //5
            "Top Hoạt Động" //6
    };
    
    public static final String[] NAME_CLASS = {
        "Chưa vào lớp", 
        "Top Kiếm", 
        "Top Tiêu", 
        "Top Kunai" , 
        "Top Cung", 
        "Top Đao", 
        "Top Quạt"
    };

    public static final String[] RANKED_NAME = {
        "%d|%d|%s|%s|%s",            // Top Đại gia: thứ hạng, classId, tên, clan,yen
        "%d|%d|%s|%s|%d",         // Top Cao Thủ: thứ hạng, classId, tên, clan, toàn năng
        "%d|%s|%d|%d",         // Top Gia tộc: thứ hạng, tên gia tộc, cấp, uy danh
        "%d|%s|%s",            // Top Hang động: thứ hạng, tên, số rương
        "%d|%s|%s",            // Top Nạp: thứ hạng, tên, số Vnđ đã ủng hộ
        "%d|%s|%s",             // Top Đại Chiến: thứ hạng, tên, số điểm
        "%d|%s|%d|%d|%d",       // Top Cao Thủ: thứ hạng, tên, cấp, toàn năng
    };

    public static final Vector[] RANKED = new Vector[7];
    public static final Vector[] RANKED_CLASS = new Vector[7];
    public static final Vector[] RANKED_CLASS_ALL = new Vector[1];
    
    
    public static HashMap<Integer, Integer> playerRanks = new HashMap<>();
    public static HashMap<Integer, HashMap<Integer, Integer>> playerRanksByClass = new HashMap<>();

    public static HashMap<Integer, Integer> caoThuRanks = new HashMap<>();          
    public static HashMap<Integer, Integer> daiGiaRanks = new HashMap<>();              
    public static HashMap<Integer, Integer> giaTocRanks = new HashMap<>();        
    public static HashMap<Integer, Integer> topupRanks = new HashMap<>();              

    public static void init() {
        TimerTask timerTask = new TimerTask() {
            @Override
            public void run() {
                refresh();
            }
        };
        long delay = 12 * 60 * 60 * 1000;
        Timer timer = new Timer("Ranked");
        timer.schedule(timerTask, 0, delay);
    }

    public static void refresh() {
        initTopDaiGia();
        initTopCaoThu();
        initTopGiaToc();
        initTopHangDong();
        initTopUp();
        initTopClassAll();
        for (byte i = 1; i < 7; i++) {
            initTopClass(i);
        }
//        Log.info("Refresh ranked success.");
    }
    
//    public static void initTopGiaTocThu7() { /// t7 đen tối
//        try ( Connection conn = DbManager.getConnection();) {
//            Vector<String> ranked = new Vector<>();
//
//            PreparedStatement stmt = conn.prepareStatement(
//                    "SELECT `id` FROM `clan` WHERE `pointWarWeek` > 1 AND `server_id` = ? ORDER BY `pointWarWeek` DESC LIMIT 10;");
//            stmt.setInt(1, Config.getInstance().getServerID());
//            ResultSet res = stmt.executeQuery();
//            int i = 1;
//            while (res.next()) {
//                int id = res.getInt("id");
//                Optional<Clan> g = Clan.getClanDAO().get(id);
//                if (g != null && g.isPresent()) {
//                    Clan clan = g.get();
//                    ranked.add(String.format(RANKED_NAME[7], i, clan.getName(),
//                            NinjaUtils.getCurrency(clan.pointWarWeek)));
//                    i++;
//                }
//            }
//            res.close();
//            stmt.close();
//            RANKED[5] = ranked;
//        } catch (SQLException ex) {
//            Log.error("init top t7 den toi", ex);
//        }
//    }

    public static void initTopClassAll() {
        Vector<String> ranked = new Vector<>();
        String sql = "SELECT p.id, p.name, p.class, " +
                     "CAST(JSON_EXTRACT(p.data, '$.totalPotential') AS INT) AS totalPotential, " +
                     "COALESCE(c.name, '-') AS clanName " +
                     "FROM players p " +
                     "LEFT JOIN clan c ON p.clan = c.id " +
                     "WHERE p.server_id = ? " +
                     "ORDER BY totalPotential DESC LIMIT 100;";

        playerRanks.clear(); 

        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, Config.getInstance().getServerID());
            try (ResultSet res = stmt.executeQuery()) {
                int rank = 1;
                while (res.next()) {
                    int playerId = res.getInt("id");
                    String name = res.getString("name");
                    int classId = res.getInt("class");
                    long totalPotential = res.getLong("totalPotential");
                    String clanName = res.getString("clanName");

                    ranked.add(String.format(RANKED_NAME[1], rank, classId, name, clanName, totalPotential));

                    playerRanks.put(playerId, rank);
                    rank++;
                }
            }
            RANKED_CLASS_ALL[0] = ranked.isEmpty() ? new Vector<>() : ranked;
        } catch (SQLException ex) {
            Log.error("init top class", ex);
            RANKED_CLASS_ALL[0] = new Vector<>();
        }
    }
    
    public static void initTopDaiGia() {
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection())) {
            Vector<String> ranked = new Vector<>();
            String sql = "SELECT p.id, p.name, p.yen, p.class, COALESCE(c.name, '-', 0) AS clanName " +
                         "FROM players p " +
                         "LEFT JOIN clan c ON p.clan = c.id " +
                         "WHERE p.yen > 0 AND p.server_id = ? " +
                         "ORDER BY p.yen DESC LIMIT 100;";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, Config.getInstance().getServerID());
            ResultSet res = stmt.executeQuery();
            daiGiaRanks.clear(); 
            int i = 1;
            while (res.next()) {
                int playerId = res.getInt("id");
                String name = res.getString("name");
                String clanName = res.getString("clanName");
                int classId = res.getInt("class");
                daiGiaRanks.put(playerId, i); 
                ranked.add(String.format(RANKED_NAME[0], i, classId, name, clanName,
                        NinjaUtils.getCurrency(res.getInt("yen"))));
                i++;
            }
            res.close();
            stmt.close();
            RANKED[3] = ranked;
        } catch (SQLException ex) {
            Log.logException("init top dai gia err", Ranked.class, ex);
        }
    }

    public static void initTopCaoThu() {
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection())) {
            Vector<String> ranked = new Vector<>();
            String query = "SELECT p.id, p.name, p.class, " +
                           "CAST(JSON_EXTRACT(p.data, \"$.exp\") AS SIGNED) AS exp, " +
                           "CAST(JSON_EXTRACT(p.data, \"$.levelUpTime\") AS SIGNED) AS levelUpTime, " +
                           "CAST(JSON_EXTRACT(p.data, \"$.totalPotential\") AS SIGNED) AS totalPotential, " +
                           "COALESCE(c.name, '-', 0) AS clanName " +
                           "FROM players p " +
                           "LEFT JOIN clan c ON p.clan = c.id " +
                           "WHERE p.server_id = ? " +
                           "ORDER BY exp DESC, levelUpTime ASC " +
                           "LIMIT 100;";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, Config.getInstance().getServerID());
            ResultSet res = stmt.executeQuery();
            ArrayList<CaoThu> list = new ArrayList<>();
            caoThuRanks.clear(); 
            while (res.next()) {
                CaoThu rankObj = new CaoThu();
                rankObj.playerId = res.getInt("id"); 
                rankObj.name = res.getString("name");
                rankObj.classId = res.getInt("class");
                long exp = res.getLong("exp");
                rankObj.level = NinjaUtils.getLevel(exp);
                rankObj.time = res.getLong("levelUpTime");
                rankObj.totalPotential = res.getLong("totalPotential");
                rankObj.clanName = res.getString("clanName");
                list.add(rankObj);
            }
            int i = 1;
            for (CaoThu c : list) {
                caoThuRanks.put(c.playerId, i);
                ranked.add(String.format(RANKED_NAME[1], i, c.classId, c.name, c.clanName, c.level));
                i++;
            }
            res.close();
            stmt.close();
            RANKED[1] = ranked;
        } catch (SQLException ex) {
            Log.logException("init top cao thu err", Ranked.class, ex);
        }
    }
    
    public static void initTopClass(byte clazz) {
        Vector<String> ranked = new Vector<>();
        String sql = "SELECT p.id, p.name, " +
                     "CAST(JSON_EXTRACT(p.data, '$.totalPotential') AS INT) AS totalPotential, " +
                     "COALESCE(c.name, '-') AS clanName " +
                     "FROM players p " +
                     "LEFT JOIN clan c ON p.clan = c.id " +
                     "WHERE p.server_id = ? AND p.class = ? " +
                     "ORDER BY totalPotential DESC LIMIT 100;";
        playerRanksByClass.computeIfAbsent((int) clazz, k -> new HashMap<>());
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, Config.getInstance().getServerID());
            stmt.setInt(2, clazz);

            try (ResultSet res = stmt.executeQuery()) {
                int rank = 1;
                while (res.next()) {
                    int playerId = res.getInt("id");
                    String name = res.getString("name");
                    long totalPotential = res.getLong("totalPotential");
                    String clanName = res.getString("clanName");
                    ranked.add(String.format(RANKED_NAME[1], rank, clazz, name, clanName, totalPotential));
                    playerRanksByClass.get((int) clazz).put(playerId, rank);
                    rank++;
                }
            }
            RANKED_CLASS[clazz] = ranked.isEmpty() ? new Vector<>() : ranked;
        } catch (SQLException ex) {
            Log.error("SQL Error in initTopClass", ex);
            RANKED_CLASS[clazz] = new Vector<>();
        }
    }

    public static void order(ArrayList<CaoThu> list) {
        Collections.sort(list, (c1, c2) -> {
            if (c1.level != c2.level) {
                return Integer.compare(c2.level, c1.level);
            } else {
                return Long.compare(c2.totalPotential, c1.totalPotential);
            }
        });
    }

    public static void initTopGiaToc() {
        Vector<String> ranked = new Vector<>();
        String sql = "SELECT id FROM clan WHERE server_id = ? ORDER BY prestige DESC, id ASC LIMIT 100;";
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, Config.getInstance().getServerID());
            ResultSet res = stmt.executeQuery();
            giaTocRanks.clear();  
            int i = 1;
            while (res.next()) {
                int clanId = res.getInt("id");
                Optional<Clan> g = Clan.getClanDAO().get(clanId);
                if (g.isPresent()) {
                    Clan clan = g.get();
                    giaTocRanks.put(clanId, i); 
                    ranked.add(String.format(RANKED_NAME[2], i, clan.getName(), clan.getLevel(), clan.getPrestige()));
                    i++;
                }
            }
            res.close();
            stmt.close();
            RANKED[2] = ranked;
        } catch (SQLException ex) {
            Log.error("init top gia toc", ex);
        }
    }

    public static void initTopHangDong() {
        Vector<String> ranked = new Vector<>();
        String sql = "SELECT `name`, `rewardPB` FROM `players` WHERE `rewardPB` > 0 AND `server_id` = ? ORDER BY `rewardPB` DESC LIMIT 100;";

        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, Config.getInstance().getServerID());
            try (ResultSet res = stmt.executeQuery()) {
                // Uncomment và xử lý nếu cần sử dụng ranked
                // int i = 1;
                // while (res.next()) {
                //     String name = res.getString("name");
                //     ranked.add(String.format(RANKED_NAME[3], i, Char.setNameVip(name),
                //             NinjaUtils.getCurrency(res.getInt("rewardPB"))));
                //     i++;
                // }
            }
            // Ví dụ: RANKED[3] = ranked;
        } catch (SQLException ex) {
            Log.error("init top hang dong", ex);
        }
    }

    public static void initTopUp() {
        Vector<String> ranked = new Vector<>();
        String sql = "SELECT players.id AS playerId, players.name, users.id AS userId, users.tongnap " +
                     "FROM players " +
                     "JOIN users ON players.user_id = users.id " +
                     "ORDER BY users.tongnap DESC LIMIT 100;";
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet res = stmt.executeQuery()) {
            topupRanks.clear(); 
            int i = 1;
            while (res.next()) {
                int userId = res.getInt("userId");
                int playerId = res.getInt("playerId");
                topupRanks.put(userId, i);  
                ranked.add(String.format(RANKED_NAME[4], i, res.getString("name"),
                        NinjaUtils.getCurrency(res.getInt("tongnap"))));
                i++;
            }
            RANKED[4] = ranked;
        } catch (SQLException ex) {
            Log.error("init top nap err", ex);
        }
    }
            
    private static void order(List<CaoThu> ranks) {

        Collections.sort(ranks, new Comparator() {

            public int compare(Object o1, Object o2) {

                Integer level1 = ((CaoThu) o1).level;
                Integer level2 = ((CaoThu) o2).level;
                int sComp = level2.compareTo(level1);
                if (sComp != 0) {
                    return sComp;
                }
                Long x1 = ((CaoThu) o1).time;
                Long x2 = ((CaoThu) o2).time;
                return x1.compareTo(x2);
            }
        });
    }
}

