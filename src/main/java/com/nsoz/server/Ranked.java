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
//import static com.nsoz.server.Server.loadListVip;
import com.nsoz.util.Log;
import com.nsoz.util.NinjaUtils;
import java.sql.SQLException;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;


public class Ranked {


    // tính bxh top
    /// t7 đen tối
    public static final String[] NAME = {
            "Top Đại gia", //0
            "Top Cao Thủ", //1
            "Top Gia tộc", //2
            "Top Hang động",//3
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
        "TOP %d: %s có %s yên",
        "TOP %d: %s - Cấp: %d - Có %s Điểm toàn năng",
        "TOP %d: Gia tộc: %s - Cấp: %d - Uy danh: %s điểm",
        "TOP %d: %s - Số rương: %s",
        "TOP %d: %s - đã ủng hộ: %s đ",
        "TOP %d: %s - Số điểm: %s điểm",
    };

    public static final Vector[] RANKED = new Vector[7];
    public static final Vector[] RANKED_CLASS = new Vector[7];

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
//        loadListVip();
        initTopDaiGia();
        initTopCaoThu();
        initTopGiaToc();
        initTopHangDong();
        initTopUp();
//        initTopGiaTocThu7(); /// t7 đen tối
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
    
    public static void initTopDaiGia() {
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection())) {
            Vector<String> ranked = new Vector<>();

            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT `name`, `yen` FROM `players` WHERE `yen` > 0 AND `server_id` = ? ORDER BY `yen` DESC LIMIT 100;");
            stmt.setInt(1, Config.getInstance().getServerID());
            ResultSet res = stmt.executeQuery();
            int i = 1;
            while (res.next()) {
                String name = res.getString("name");
                ranked.add(String.format(RANKED_NAME[0], i, name,
                        NinjaUtils.getCurrency(res.getInt("yen"))));
                i++;
            }
            res.close();
            stmt.close();
            RANKED[0] = ranked;
        } catch (SQLException ex) {
            Log.logException("init top dai gia err",Ranked.class,ex);

        }
    }

    public static void initTopCaoThu() {
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection())) {
            Vector<String> ranked = new Vector<>();

            String query = "SELECT `name`, " +
                           "CAST(JSON_EXTRACT(data, \"$.exp\") AS SIGNED) AS `exp`, " +
                           "CAST(JSON_EXTRACT(data, \"$.levelUpTime\") AS SIGNED) AS `levelUpTime`, " +
                           "CAST(JSON_EXTRACT(data, \"$.totalPotential\") AS SIGNED) AS `totalPotential` " +
                           "FROM players " +
                           "WHERE `server_id` = ? " +
                           "ORDER BY `exp` DESC, `levelUpTime` ASC " +
                           "LIMIT 100;";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, Config.getInstance().getServerID());
            ResultSet res = stmt.executeQuery();
            ArrayList<CaoThu> list = new ArrayList<>();
            while (res.next()) {
                CaoThu rank = new CaoThu();
                long exp = res.getLong("exp");
                rank.level = NinjaUtils.getLevel(exp);
                rank.time = res.getLong("levelUpTime");
                rank.name = res.getString("name");
                rank.totalPotential = res.getLong("totalPotential"); 
                list.add(rank);
            }
            order(list);
            int i = 1;
            for (CaoThu c : list) {
                int level = c.level;
                String time = NinjaUtils.milliSecondsToDateString(c.time, "yyyy/MM/dd HH:mm:ss aa");
                ranked.add(String.format(RANKED_NAME[1], i, c.name, level, c.totalPotential));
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
        String query = "SELECT `name`, " +
                       "CAST(JSON_EXTRACT(data, \"$.exp\") AS INT) AS `exp`, " +
                       "CAST(JSON_EXTRACT(data, \"$.levelUpTime\") AS INT) AS `levelUpTime`, " +
                       "CAST(JSON_EXTRACT(data, \"$.totalPotential\") AS INT) AS `totalPotential` " +
                       "FROM players " +
                       "WHERE `server_id` = ? AND `class` = ? " +
                       "ORDER BY `exp` DESC, `levelUpTime` ASC LIMIT 100;";

        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, Config.getInstance().getServerID());
            stmt.setInt(2, clazz);

            try (ResultSet res = stmt.executeQuery()) {
                ArrayList<CaoThu> list = new ArrayList<>();
                while (res.next()) {
                    CaoThu rank = new CaoThu();
                    long exp = res.getLong("exp");
                    rank.level = NinjaUtils.getLevel(exp);
                    rank.time = res.getLong("levelUpTime");
                    rank.name = res.getString("name");
                    rank.totalPotential = res.getLong("totalPotential");
                    list.add(rank);
                }
                order(list);
                int i = 1;
                for (CaoThu c : list) {
                    int level = c.level;
                    String time = NinjaUtils.milliSecondsToDateString(c.time, "yyyy/MM/dd HH:mm:ss aa");
                    ranked.add(String.format(RANKED_NAME[1], i, c.name, level, c.totalPotential));
                    i++;
                }
            }
            RANKED_CLASS[clazz] = ranked;
        } catch (SQLException ex) {
            Log.error("init top class", ex);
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
        String query = "SELECT id FROM clan WHERE level > 1 AND server_id = ? ORDER BY level DESC LIMIT 100;";
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection());
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, Config.getInstance().getServerID());
            try (ResultSet res = stmt.executeQuery()) {
                int dbCount = 0;
                int displayIndex = 1;
                while (res.next()) {
                    dbCount++;
                    int id = res.getInt("id");
                    Optional<Clan> optionalClan = Clan.getClanDAO().get(id);
                    if (optionalClan != null && optionalClan.isPresent()) {
                        Clan clan = optionalClan.get();
                        ranked.add(String.format(RANKED_NAME[2], displayIndex, clan.getName(), clan.getLevel(), clan.getPrestige()));
                        displayIndex++;
                    }
                }
            }
            RANKED[2] = ranked;
        } catch (SQLException ex) {
            Log.error("init top gia toc", ex);
        }
    }


    public static void initTopHangDong() {
        try(Connection conn = LeakAwareConnection.wrap(DbManager.getConnection())) {
            Vector<String> ranked = new Vector<>();

            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT `name`, `rewardPB` FROM `players` WHERE `rewardPB` > 0 AND `server_id` = ? ORDER BY `rewardPB` DESC LIMIT 10;");
            stmt.setInt(1, Config.getInstance().getServerID());
            ResultSet res = stmt.executeQuery();
            int i = 1;
            while (res.next()) {
                ranked.add(String.format(RANKED_NAME[3], i, res.getString("name"),
                        NinjaUtils.getCurrency(res.getInt("rewardPB"))));
                i++;
            }
            res.close();
            stmt.close();
            RANKED[3] = ranked;
        } catch (SQLException ex) {
            Log.logException("init top hang dong err",Ranked.class,ex);

        }
    }
    
    private static void initTopUp() {
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection())) {
            Vector<String> ranked = new Vector<>();
            boolean useServerFilter = true; 
            String sql = "SELECT players.`name`, users.`tongnap` " +
                         "FROM players " +
                         "JOIN users ON players.user_id = users.id " +
                         (useServerFilter ? "WHERE players.server_id = ? " : "") + 
                         "ORDER BY users.tongnap DESC " +
                         "LIMIT 100;";

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                if (useServerFilter) {
                    stmt.setInt(1, Config.getInstance().getServerID());
                }

                try (ResultSet res = stmt.executeQuery()) {
                    int i = 1;
                    while (res.next()) {
                        ranked.add(String.format(RANKED_NAME[4], i, res.getString("name"),
                                NinjaUtils.getCurrency(res.getInt("tongnap"))));
                        i++;
                    }
                }
            }

            RANKED[4] = ranked;
        } catch (SQLException ex) {
            Log.logException("init top nap err", Ranked.class, ex);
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

class CaoThu {

    public String name;
    public int classId;
    public long time;
    public int level;
    public long totalPotential;
    String clanName; 
    public int playerId;
}

