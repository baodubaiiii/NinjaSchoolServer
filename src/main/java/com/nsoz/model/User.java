package com.nsoz.model;

import com.nsoz.ability.AbilityFromEquip;
import com.nsoz.api.Ex;
import com.nsoz.clan.Clan;
import com.nsoz.clan.Member;
import com.nsoz.constants.ItemName;
import com.nsoz.constants.SQLStatement;
import com.nsoz.db.jdbc.DbManager;
import com.nsoz.event.Event;
import com.nsoz.fashion.FashionFromEquip;
import com.nsoz.item.Equip;
import com.nsoz.item.Item;
import com.nsoz.item.ItemFactory;
import com.nsoz.item.ItemTemplate;
import com.nsoz.item.Mount;
import com.nsoz.map.Map;
import com.nsoz.map.MapManager;
import com.nsoz.mob.Mob;
import com.nsoz.mob.MobManager;
import com.nsoz.mob.MobTemplate;
import com.nsoz.network.Controller;
import com.nsoz.network.Message;
import com.nsoz.network.Service;
import com.nsoz.network.Session;
import com.nsoz.server.Config;
import com.nsoz.server.GlobalService;
import com.nsoz.server.NinjaSchool;
import com.nsoz.server.Server;
import static com.nsoz.server.Server.title;
import static com.nsoz.server.Server.link_web;
import com.nsoz.server.ServerManager;
import com.nsoz.task.TaskOrder;
import com.nsoz.util.Log;
import com.nsoz.util.NinjaUtils;
import org.mindrot.jbcrypt.BCrypt;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class User {

    public static void newPlay(String rand, User us) {
        try (Connection conn = DbManager.getConnection();) {

            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM `users` WHERE `username` = ? LIMIT 1;",
                    ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_READ_ONLY);

            try {
                stmt.setString(1, rand);
                ResultSet result = stmt.executeQuery();
                if (!result.first()) {
                    PreparedStatement stmt2 = conn.prepareStatement(
                            "INSERT INTO `users`(`username`, `password`, `online`, `luong`) VALUES (?, ?, ?, ?);");
                    try {
                        stmt2.setString(1, rand);
                        stmt2.setString(2, "kitakeyos");
                        stmt2.setInt(3, 0);
                        stmt2.setInt(4, 999);
                        stmt2.executeUpdate();
                    } finally {
                        stmt2.close();
                    }
                }
                result.close();
            } finally {
                stmt.close();
            }
        } catch (SQLException ex) {
        }
    }

    private static Object LOCK = new Object();
    private static int a = 0;
    public int upDieEndMp;
    
    public Session session;
    public Service service;
    public Vector<Char> chars;
    public int id;
    public String username;
    public String password;
    public int maBaoVe;
    public String random;
    private byte status;
    public Timestamp banUntil;
    public int gold;
    public Char sltChar;
    public boolean receivedFirstGift;
    public long lastAttendance;
    public boolean isLoadFinish;
    public boolean isEntered;
    public boolean isCleaned;
    public boolean isDuplicate;
    public int[] levelRewards = new int[5];
    public List<Integer> roles = new ArrayList<>();
    public int role;
    public ArrayList<String> IPAddress;
    private boolean saving;
    public int tongnap;
    public int activated;
    public int balance;
    private Timestamp khaimoUntil;
    
    public static HashMap<String, Long> timeWaitLogin = new HashMap();
    public int[] giftLogin;
    public int dayLogin;
    public long lastLogoutTime;
    public long lastLoginTime;
    
    private static final String[] event_sv = new String[] { "PHỤ NỮ VIỆT NAM",
                                                            "KOROKING",
                                                            "TRUNG THU", 
                                                            "HALLOWEEN", 
                                                            "NOEL",
                                                            "TẾT NGUYÊN ĐÁN",
                                                            "QUỐC TẾ PHỤ NỮ",
                                                            "HÈ"};

    public User(Session client, String username, String password, String random) {
        this.session = client;
        this.service = client.getService();
        this.username = username;
        this.password = password;
        this.random = random;
    }

//     public HashMap<String, Object> getUserMap() {

//         try (Connection conn = DbManager.getConnection();) {
//             ArrayList<HashMap<String, Object>> list;

//             PreparedStatement stmt = conn.prepareStatement(SQLStatement.GET_USER, ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_READ_ONLY);
//             stmt.setString(1, this.username);
//             ResultSet data = stmt.executeQuery();
//             try {
//                 list = DbManager.convertResultSetToList(data);
//             } finally {
//                 data.close();
//                 stmt.close();
//             }
//             if (list.isEmpty()) {
//                 return null;
//             }
//             HashMap<String, Object> map = list.get(0);
//             if (map != null) {
//                 String passwordHash = (String) map.get("password");
//                 // if (!passwordHash.equals(password)) {
//                 //     return null;
//                 // }
// //                if (!StringUtils.checkPassword(passwordHash, password)) {
// //                    return null;
// //                }
//                 if (!BCrypt.checkpw(password, passwordHash)) {
//                     return null;
//                 }
//             }
//             return map;
//         } catch (SQLException e) {
//             Log.logException("getUserMap() err", User.class, e);
//         }
//         return null;
//     }
public HashMap<String, Object> getUserMap() {
    try (Connection conn = DbManager.getConnection();) {
        ArrayList<HashMap<String, Object>> list;

        PreparedStatement stmt = conn.prepareStatement(SQLStatement.GET_USER, ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_READ_ONLY);
        stmt.setString(1, this.username);
        ResultSet data = stmt.executeQuery();
        try {
            list = DbManager.convertResultSetToList(data);
        } finally {
            data.close();
            stmt.close();
        }

        if (list.isEmpty()) {
            return null;
        }

        HashMap<String, Object> map = list.get(0);
        if (map != null) {
            String passwordHash = (String) map.get("password");
//                if (!passwordHash.equals(password)) {
//                    return null;
//                }
            if (passwordHash != null && passwordHash.startsWith("$2b$")) {
                passwordHash = "$2a$" + passwordHash.substring(4);
            }
            if (!BCrypt.checkpw(password, passwordHash)) {
                return null;
            }
        }
        return map;
    } catch (SQLException e) {
        Log.logException("getUserMap() err", User.class, e);
    }

    return null;
}


    public void login() {
        if (a == 0) {

            a++;
        }
        try {
            String title = String.join(", ", Server.title);
            if (username.equals("-1") && password.equals("12345")) {
                service.serverDialog("Bạn hãy liên hệ admin để đăng kí hoặc truy cập trang web https://ninjaschoolmobile.com để đăng ký");
                return;
            }
            Pattern p = Pattern.compile("^[a-z0-9]+$");
            Matcher m1 = p.matcher(username);
            if (!m1.find()) {
                service.serverDialog("Tên tài khoản có kí tự lạ.");
                return;
            }
            HashMap<String, Object> map = getUserMap();
            if (map == null) {
                if (Config.getInstance().getServerID() == 2) {
                    this.username = this.username + "sv2";
                    map = getUserMap();
                    this.isDuplicate = true;
                }
                if (map == null) {
                    service.serverDialog("Tài khoản hoặc mật khẩu không chính xác. Vui lòng truy cập https://ninjaschoolmobile.com để đăng ký");
                    return;
                }
            }

            this.id = (int) ((long) (map.get("id")));
            this.role = (int) map.get("role");
            this.lastAttendance = (long) map.get("last_attendance_at");
            this.receivedFirstGift = (int) map.get("received_first_gift") == 1;
            this.gold = (int) map.get("luong");
            this.balance = (int) map.get("balance");
            this.getRoles();
            this.tongnap = (int) map.get("tongnap");
            this.status = (byte) ((int) map.get("status"));
            this.activated = (byte) ((int) map.get("activated"));
            Object obj = map.get("ban_until");
            if (obj != null) {
                this.banUntil = (Timestamp) obj;
                long now = System.currentTimeMillis();
                long timeRemaining = banUntil.getTime() - now;
                if (timeRemaining > 0) {
                    service.serverDialog(String.format("Tài khoản bị khóa trong %s. Vui lòng liên hệ admin để biết thêm chi tiết.", NinjaUtils.timeAgo((int) (timeRemaining / 1000))));
                    return;
                }
            }

            if (this.status == 0) {
                service.serverDialog("Tài khoản đã bị khoá. Vui lòng liên hệ admin để biết thêm chi tiết!");
                return;
            }

            // if (Config.getInstance().SERVER == 2) {
            JSONArray rewards = (JSONArray) JSONValue.parse(map.get("level_reward").toString());
            for (int i = 0; i < 5; i++) {
                this.levelRewards[i] = Integer.parseInt(rewards.get(i).toString());
            }
            // }
            this.dayLogin = (int) map.get("dayLogin");
            JSONArray rewardLogin = (JSONArray) JSONValue.parse(map.get("giftLogin").toString()); /// quà nạp
            this.giftLogin = new int[rewardLogin.size()];
            for (int i = 0; i < rewardLogin.size(); i++) {
                this.giftLogin[i] = Integer.parseInt(rewardLogin.get(i).toString());
            }
            this.lastLoginTime = (long) map.get("last_login_time");
            
            this.IPAddress = new ArrayList<>();
            obj = map.get("ip_address");
            if (obj != null) {
                String str = obj.toString();
                if (!str.equals("")) {
                    JSONArray jArr = (JSONArray) JSONValue.parse(str);
                    int size = jArr.size();
                    for (int i = 0; i < size; i++) {
                        IPAddress.add(jArr.get(i).toString());
                    }
                }
            }
            if (!IPAddress.contains(session.IPAddress)) {
                IPAddress.add(session.IPAddress);
            }
            synchronized (LOCK) {
                User u = ServerManager.findUserByUsername(this.username);
                if (u != null && !u.isCleaned) {
                    service.serverDialog("Tài khoản đã có người đăng nhập.");
                    if (u.session != null && u.session.getService() != null) {
                        u.session.getService().serverDialog("Có người đăng nhập vào tài khoản của bạn.");
                    }
                    NinjaUtils.setTimeout(() -> {
                        try {
                            if (!u.isCleaned) {
                                u.session.disconnect();
                            }
                        } catch (Exception e) {
                        } finally {
                            ServerManager.removeUser(u);
                        }
                    }, 1000);
                    return;
                }
                ServerManager.addUser(this);
            }
            Object khaimo = map.get("date_khaimo");
            if (khaimo != null){
                this.khaimoUntil = (Timestamp) khaimo;
                long now = System.currentTimeMillis();
                long timeRemaining = khaimoUntil.getTime() - now;
                if (timeRemaining > 0){
                    long days = timeRemaining / (1000 * 60 * 60 * 24);
                    long hours = (timeRemaining % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60);
                    long minutes = (timeRemaining % (1000 * 60 * 60)) / (1000 * 60);
                    long seconds = (timeRemaining % (1000 * 60)) / 1000;
                    StringBuilder timeLeft = new StringBuilder();
                    if (days > 0) {
                        timeLeft.append(String.format("%d ngày ", days));
                    }
                    if (hours > 0 || days > 0) { 
                        timeLeft.append(String.format("%d giờ ", hours));
                    }
                    if (minutes > 0 || hours > 0 || days > 0) { 
                        timeLeft.append(String.format("%d phút ", minutes));
                    }
                    if (seconds > 0 || minutes > 0 || hours > 0 || days > 0) { 
                        timeLeft.append(String.format("%d giây", seconds));
                    }
                    service.serverDialog(String.format("Server sẽ khai mở vào %s, vui lòng chờ %s nữa.", 
                            NinjaUtils.formatTimestamp(khaimoUntil), timeLeft.toString()));
                    return;
                }
            }
            if (a == 1) {

                a++;
            }
            this.isLoadFinish = true;
        } catch (Exception ex) {
            Log.error("login err", ex);
        }
    }

    public void forceOutOtherServer() {
        try {
            if (this.sltChar != null) {
                if (!this.isCleaned) {
                    ((Service) this.session.getService()).serverDialog("Có người đăng nhập vào tài khoản của bạn.");
                    this.session.disconnect();
                }
            }
            setOffline();
        } catch (Exception e) {

        }
    }

    public void setOffline() {
        try {

            DbManager.executeUpdate("UPDATE `users` SET `online` = ? WHERE `id`=?", 0, this.id);
            if (this.sltChar != null) {
                DbManager.executeUpdate("UPDATE `players` SET `online` = ? WHERE `id` = ?", 0, this.sltChar.id);
            }

        } catch (Exception e) {
            Log.logException("Lỗi set offline all: ", User.class, e);

        }
    }
        
    public void initCharacterList() {

        try (Connection conn = DbManager.getConnection();) {
            PreparedStatement stmt = conn.prepareStatement("SELECT `players`.`id`, `players`.`name`, `players`.`gender`, `players`.`class`, `players`.`last_logout_time`, `players`.`head`, `players`.`head2`, `players`.`body`, `players`.`weapon`, `players`.`leg`, `players`.`online`, CAST(JSON_EXTRACT(data, \"$.exp\") AS INT) AS `exp` FROM `players` WHERE `players`.`user_id` = ? AND `players`.`server_id` = ? ORDER BY `players`.`last_logout_time` DESC LIMIT 3;");
            stmt.setInt(1, this.id);
            stmt.setInt(2, Config.getInstance().getServerID());
            ResultSet data = stmt.executeQuery();
            try {
                this.chars = new Vector<>();
                while (data.next()) {
                    int id = data.getInt("id");
                    Char _char = new Char(id);
                    _char.loadDisplay(data);
                    this.chars.add(_char);
                }
            } finally {
                data.close();
                stmt.close();

            }
        } catch (Exception ex) {
            Log.logException("Lỗi init nhân vật:", User.class, ex);

        }
    }

    public void createCharacter(Message ms) {
        try (Connection conn = DbManager.getConnection();) {
//            if (true) {
//                service.serverDialog("Chức năng này tạm bảo trì.");
//                return;
//            }
            if (this.chars.size() >= 3) {
                service.serverDialog("Bạn chỉ được tạo tối đa 3 nhân vật.");
                return;
            }
            String name = ms.reader().readUTF();
            
            if (name.length() < 5 || name.length() > 15) {
                service.serverDialog("Tên nhân vật chỉ cho phép từ 5 đến 15 ký tự!");
                return;
            }

            Pattern p = Pattern.compile("^[\\p{L}\\-_]+$");
            Matcher m = p.matcher(name);
            if (!m.matches()) {
                service.serverDialog("Tên nhân vật chỉ được chứa chữ cái, dấu, gạch ngang (-), gạch dưới (_).");
                return;
            }
//            Pattern p = Pattern.compile("^[a-z0-9]+$");
//            Matcher m1 = p.matcher(name);
//            if (!m1.find()) {
//                service.serverDialog("Tên nhân vật không được chứa ký tự đặc biệt!");
//                return;
//            }
            
            byte gender = ms.reader().readByte();
            byte head = ms.reader().readByte();
            byte[] h = null;
            if (gender == 0) {
                h = new byte[]{11, 26, 27, 28};
                gender = 0;
            } else {
                h = new byte[]{2, 23, 24, 25};
                gender = 1;
            }
            byte temp = h[0];
            for (byte b : h) {
                if (head == b) {
                    temp = b;
                    break;
                }
            }
            head = temp;
            if (name.length() < 5 || name.length() > 15) {
                service.serverDialog("Tên tài khoản chỉ cho phép từ 5 đến 15 ký tự!");
                return;
            }

            try (Connection conn2 = DbManager.getConnection()) {
                PreparedStatement statement = conn2.prepareStatement("SELECT * FROM `players` WHERE `user_id` = ?;", ResultSet.TYPE_SCROLL_SENSITIVE,
                        ResultSet.CONCUR_READ_ONLY);
                statement.setInt(1, this.id);
                ResultSet check = statement.executeQuery();

                if (check.last()) {
                    if (check.getRow() >= 3) {
                        service.serverDialog("Bạn đã tạo tối đa số nhân vật!");
                        return;
                    }
                }
                check.close();
                statement.close();
            } catch (Exception e) {
                Log.logException("Lỗi tạo nhân vật: ", User.class, e);

            }

            try (Connection conn3 = DbManager.getConnection()) {

                PreparedStatement statement = conn3.prepareStatement("SELECT * FROM `players` WHERE `name` = ?;", ResultSet.TYPE_SCROLL_SENSITIVE,
                        ResultSet.CONCUR_READ_ONLY);
                statement.setString(1, name);
                ResultSet check = statement.executeQuery();

                if (check.last()) {
                    if (check.getRow() > 0) {
                        service.serverDialog("Tên nhân vật đã tồn tại!");
                        return;
                    }
                }

                check.close();
                statement.close();
            } catch (Exception e) {
                Log.logException("Lỗi kiểm tra  nhân vật: ", User.class, e);

            }

            try {
                DbManager.executeUpdate(
                        "INSERT INTO players(`user_id`, `server_id`, `name`, `gender`, `head`, `xu`, `yen`, `skill`, `equiped`, `bag`, `box`, `mount`, `effect`, `friends`,`data`,`fashion`,`bijuu`,`enemies`) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,?,?,?,?)",
                         this.id, Config.getInstance().getServerID(), name, gender, head, 0, 0, "[{\"id\":0,\"point\":0}]", "[]", "[]", "[]", "[]", "[]", "[]",
                        "{\"numberUseExpanedBag\":0,\"pointAo\":0,\"limitKyNangSo\":0,\"auto\":{\"type_pick_item\":0,\"range\":-1},\"pointPhu\":0,\"pointVuKhi\":0,\"countLoopBoss\":2,\"pointUyDanh\":0,\"pointNon\":0,\"countPB\":0,\"hieuChien\":0,\"limitBangHoa\":0,\"pointNgocBoi\":0,\"exp\":0,\"pointPB\":0,\"pointTinhTu\":0,,\"totalPotential\":0\"reward\":\"[false,false,false,false,false]\",\"limitPhongLoi\":0,\"pointGangTay\":0,\"pointNhan\":0,\"pointLien\":0,\"pointGiay\":0,\"countDoneTaskDay\":20,\"countFinishDay\":20,\"levelUpTime\":0,\"expDown\":0,\"limitTiemNangSo\":0,\"pointQuan\":0}",
                        "[]", "[]", "[]");
DbManager.executeUpdate(
                        "INSERT INTO `evens_plays` (`user_id`, `times`) VALUES (?, ?)", this.id, 0);
DbManager.executeUpdate(
                        "INSERT INTO `online_status` (`user_id`, `day`) VALUES (?, ?, ?, ?)", this.id, 1);
            } catch (Exception e) {
                Log.logException("Lỗi thêm  nhân vật: ", User.class, e);

                throw new RuntimeException(e);
            }
            initCharacterList();

            service.selectChar(chars);
        } catch (IOException | SQLException e) {
            Log.logException("create char err", User.class, e);
            service.serverDialog("Tạo nhân vật thất bại!");
        }
    }
    
    public Char getCharByName(String name) {
        name = Char.getRealName(name);
        for (Char _char : this.chars) {
            if (_char.name.equals(name)) {
                return _char;
            }
        }
        return null;
    }

    public void selectChar(Message ms) {
//        System.out.println("Thong Tin Nhan Vat");
        try {
            if (NinjaSchool.isStop) {
                service.serverDialog("Hệ thống Máy chủ bảo trì vui lòng thoát game để tránh mất dữ liệu.");
                Thread.sleep(1000);
                if (!isCleaned) {
                    session.disconnect();
                }
                return;
            }
            if (isEntered) {
                return;
            }
            String name = ms.reader().readUTF();
            name = Char.getRealName(name);
            if (chars == null) {
                return;
            }
            forceOutOtherServer();
            sltChar = getCharByName(name);
            if (sltChar == null) {
                session.disconnect();
                return;
            }

            if (sltChar.online) {
                service.serverDialog("Nhân vật chưa lưu xong dữ liệu.");
                Thread.sleep(1000);
                if (!isCleaned) {
                    session.disconnect();
                }
                return;
            }
            chars = null;
            if (sltChar != null) {
                long now = System.currentTimeMillis();
                long lastTime = sltChar.lastLogoutTime + 200;
                int num = (int) ((lastTime - now) / 1000);
                if (num > 0) {
                    service.serverDialog("Bạn chỉ có thể vào lại game sau " + num + " giây nữa");
                    return;
                }
                if (!sltChar.load()) {
                    session.disconnect();
                    return;
                }
                sltChar.user = this;
                if (sltChar.coin < 0 || sltChar.coinInBox < 0 || sltChar.yen < 0 || this.gold < 0) {
                    lock();
                    return;
                }
                Controller controller = (Controller) session.getMessageHandler();
                controller.setChar(sltChar);
                sltChar.setService(this.service);
                sltChar.setLanguage(session.language);
                service.setChar(this.sltChar);
                byte zoneId = 0;
                int map = sltChar.mapId;
                Map m = MapManager.getInstance().find(map);
                if (m.tilemap.isNotSave()) {
                    map = sltChar.saveCoordinate;
                }
                boolean isException = false;
                try {
                    zoneId = NinjaUtils.randomZoneId(map);
                    if (zoneId == -1) {
                        isException = true;
                    }
                } catch (Exception e) {
                    isException = true;
                }
                if (isException) {
                    map = sltChar.saveCoordinate;
                    zoneId = NinjaUtils.randomZoneId(map);
                    short[] xy = NinjaUtils.getXY(map);
                    sltChar.setXY(xy[0], xy[1]);
                }
                this.sltChar.setFashionStrategy(new FashionFromEquip());
                this.sltChar.setAbilityStrategy(new AbilityFromEquip());
                this.sltChar.setAbility();
                this.sltChar.hp = this.sltChar.maxHP;
                this.sltChar.mp = this.sltChar.maxMP;
                sltChar.setFashion();
                sltChar.invite = new Invite();

                long count = ServerManager.count(this.id);
                if (count > 1) {
                    service.serverDialog("Bạn đang cố tình phá hoại game.");
                    User getUser = ServerManager.findUserByUserID(this.id);

                    NinjaUtils.setTimeout(() -> {
                        this.session.disconnect();
                        if (getUser != null) {
                            getUser.session.disconnect();
                        }
                        // this.lock("BUG chọn 2 nhân vật");
                    }, 1000);
                    return;
                }

                Char getChar = ServerManager.findCharByName(Char.getRealName(sltChar.name));
                if (getChar != null) {
                    service.serverDialog("Tài khoản đã có người đăng nhập.");
                    NinjaUtils.setTimeout(() -> {
                        // this.lock("BUG chọn nhân vật");
                        this.session.disconnect();
                        getChar.user.session.disconnect();
                    }, 500);
                    return;
                }

                ServerManager.addChar(sltChar);
                History history = new History(sltChar.id, History.ONLINE);
                for (Item item : sltChar.bag) {
                    if (item != null) {
                        history.addItem(History.HANH_TRANG, item);
                    }
                }
                for (Item item : sltChar.box) {
                    if (item != null) {
                        history.addItem(History.RUONG_DO, item);
                    }
                }
                for (Equip item : sltChar.equipment) {
                    if (item != null) {
                        history.addItem(History.TRANG_BI, item);
                    }
                }
                for (Mount item : sltChar.mount) {
                    if (item != null) {
                        history.addItem(History.THU_CUOI, item);
                    }
                }
                this.service.sendDataBox();
                this.service.loadAll();
                if (map >= 139 && map <= 148) {
                    short[] xy = NinjaUtils.getXY(22);
                    sltChar.setXY(xy[0], xy[1]);
                    map = 22;
                }
                
                MapManager.getInstance().joinZone(sltChar, map, zoneId);
//                service.onBijuuInfo(sltChar);
                service.onBijuuInfo(this.id, sltChar.bijuu);
                isEntered = true;
                sltChar.getEm().displayAllEffect(service, null, sltChar);
                for (Item item : sltChar.bag) {
                    if (item != null) {
                        if (item.template.isTypeBody() || item.template.isTypeMount()
                                || item.template.isTypeNgocKham()) {
                            service.itemInfo(item, (byte) 3, (byte) item.index);
                        }
                    }
                }
                if (sltChar.equipment[ItemTemplate.TYPE_THUNUOI] != null) {
                    sltChar.getEm().setEffectPet();
                }
                Clan clan = sltChar.clan;
                if (clan != null) {
                    Member mem = clan.getMemberByName(name);
                    if (mem != null) {
                        mem.setOnline(true);
                        mem.setChar(sltChar);
                    }
                    clan.getClanService().requestClanMember();
                }
                service.sendSkillShortcut("OSkill", sltChar.onOSkill, (byte) 0);
                service.sendSkillShortcut("KSkill", sltChar.onKSkill, (byte) 0);
                service.sendSkillShortcut("CSkill", sltChar.onCSkill, (byte) 0);
                if (sltChar.taskMain != null) {
                    sltChar.updateTaskLevelUp();
                    this.service.sendTaskInfo();
                }
                for (TaskOrder task : sltChar.taskOrders) {
                    service.sendTaskOrder(task);
                }
                StringBuilder sb = new StringBuilder();

                long currentTime = System.currentTimeMillis();
                long sessionOfflineTime = currentTime - sltChar.lastLogoutTime;
                long maxOfflineTime = 48L * 3600 * 1000;
                long remainingOfflineTime = maxOfflineTime - sltChar.accumulatedOfflineTime;
                if (remainingOfflineTime <= 0) {
                    return;
                }
                if (sltChar.level < 30) {
                    return;
                }
                long effectiveOfflineTime = Math.min(sessionOfflineTime, remainingOfflineTime);
                sltChar.accumulatedOfflineTime += effectiveOfflineTime;
                sltChar.offlineTime = sltChar.accumulatedOfflineTime;
                if (effectiveOfflineTime > 0) {
                    MobTemplate fakeTemplate = MobManager.getInstance().getRandomMobByLevel(sltChar.level);
                    if (fakeTemplate == null) {
                        fakeTemplate = MobManager.getInstance().find(1);
                    }
                    Mob fakeMob = new Mob((short) fakeTemplate.getId(), false);
                    fakeMob.template = fakeTemplate;
                    fakeMob.level = (short) fakeTemplate.getLevel();
                    fakeMob.isBoss = false;
                    fakeMob.levelBoss = 0;

                    int fakeDame = sltChar.damage;
                    long totalHits = effectiveOfflineTime / 500;
                    long expPerHit = sltChar.calculateExpFromMob(fakeMob, fakeDame);
                    if (expPerHit <= 0) {
                        expPerHit = 10000;
                    }
                    double offlineExpMultiplier = 0.2; 
                    long totalExpGained = (long) ((expPerHit * totalHits * offlineExpMultiplier) / 150.0);
                    long yenPerHour = 100_000L * (sltChar.level / 10 + 1);
                    double offlineHours = effectiveOfflineTime / 3600000.0;
                    long yenGained = (long) (yenPerHour * offlineHours);
                    
                    sltChar.offlineExpBuffer += totalExpGained;
                    sltChar.offlineYenBuffer += yenGained;

                    double expClaimMultiplier = 0.4;
                    long claimableExp = (long) (sltChar.offlineExpBuffer * expClaimMultiplier);
                    long claimableYen = (long) (sltChar.offlineYenBuffer * expClaimMultiplier);
                    long totalTime = sltChar.offlineTime;
                    long hours = totalTime / 3600000;
                    long minutes = (totalTime % 3600000) / 60000;
                    long seconds = (totalTime % 60000) / 1000;
                    String message = String.format(
                            "Thời gian offline: %dh %dm %ds\nExp tích lũy: %s\nYên tích lũy: %s\n\n",
                            hours, minutes, seconds,
                            NinjaUtils.formatNumber(claimableExp),
                            NinjaUtils.formatNumber(claimableYen)
                    );

                    sb.append(message);
                }
                if (!sltChar.message.equals("")) {
                    this.service.showAlert("Hệ thống", sltChar.message);
                    sltChar.message = "";
                } else {
                    int Exp = Server.exp_server.isEmpty() ? 0 : Server.exp_server.get(0);
                    String title = String.join(", ", Server.title);
                    String notification = Config.getInstance().getNotification();
                    int bip = NinjaUtils.nextInt(100, 500);
                    Event event = Event.getEvent();

                    StringBuilder alertBuilder = new StringBuilder();
                    alertBuilder.append(sb.toString()); 

                    if (event != null) {
                        int eventId = event.getId();
                        if (eventId >= 0 && eventId < event_sv.length) {
                            alertBuilder.append("- Server Đang Diễn Ra Sự Kiện: ").append(event_sv[eventId]).append("\n");
                        }
                    }

                    if (Config.getInstance().getEXP() > 1) {
                        alertBuilder.append("- Server đang X").append(Exp).append(" kinh nghiệm\n");
                    }

                    if (notification != null) {
                        this.service.showAlert(
                            "Thông Báo",
                            "Chào mừng bạn đến với " + title + "\n\n" +
                            "- TRANG CHỦ : " + link_web + " \n" +
                            "- Chúc Bạn Chơi Game Vui Vẻ \n\n" +
                            alertBuilder.toString()
                        );
                    }
                }

//                loadNotify();
                Ex.onUserLogin(this.id);
                Ex.onUserLoginItem(sltChar.name);
                DbManager.executeUpdate("UPDATE `users` SET `online` = ? WHERE `id` = ?", 1, this.id);

                sltChar.lastLoginTime = System.currentTimeMillis();
                this.lastLoginTime = System.currentTimeMillis();
                DbManager.executeUpdate("UPDATE `players` SET `online` = ?, `last_login_time` = ? WHERE `id` = ? LIMIT 1;", 1, sltChar.lastLoginTime, sltChar.id);
                DbManager.executeUpdate("UPDATE `users` SET `last_login_time` = ? WHERE `id` = ? LIMIT 1;", this.lastLoginTime, this.id);
                
                sltChar.goldUnpaid();
//                sltChar.giftcodeUnpaid();
                
                sltChar.checkExpireMount();
                session.setName(Char.getRealName(sltChar.name));
                //long tongNaps = sltChar.getTongNaps(sltChar);
                // if(tongNaps >= 7000000){
                //     String namechao = "Hệ Thống";
                //     String textchao = sltChar.name +" đã quay trở lại ";
                //     GlobalService.getInstance().chat(namechao, textchao);
                // }else if(tongNaps >= 5000000 && tongNaps < 7000000){
                //     String namechao = "Hệ Thống";
                //     String textchao = sltChar.name +" đã quay trở lại ";
                //     GlobalService.getInstance().chat(namechao, textchao);
                // }else if(tongNaps >= 3000000 && tongNaps < 5000000){
                //     String namechao = "Hệ Thống";
                //     String textchao = sltChar.name +" đã quay trở lại ";
                //     GlobalService.getInstance().chat(namechao, textchao);
                // }
                if (this.isDuplicate) {
                    this.service.showAlert("Quan Trọng", "Tên đăng nhập của bạn đang bị trùng lặp với một tài khoản khác, hiện tại tên đăng nhập của bạn là: " + this.username + ".\nĐể thuận tiện hơn trong việc đăng nhập, bạn hãy đổi tên đăng nhập bằng cách gặp Tajima tại làng Tone. Chọn Đổi Tên Đăng Nhập, nhập tên đăng nhập mới và mật khẩu và nhấn xác nhận");
                    Item item1 = ItemFactory.getInstance().newItem(ItemName.THE_DOI_TEN);
                    sltChar.changeCharname(item1);
                }
                if (sltChar.isCool()) {
                    sltChar.serverMessage("Lạnh quá, sức đánh và khả năng hồi phục của bạn bị giảm đi 50%, hãy tìm gosho để mua lãnh dược!");
                }
            } else {
                session.disconnect();
            }

        } catch (Exception ex) {
            Logger.getLogger(User.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public boolean isAdmin() {
        return this.roles.contains(1);
    }

    public boolean isAgency() {
        return this.roles.contains(2);
    }

    public boolean isMod() {
        return this.roles.contains(3);
    }
//
//    private void loadNotify() {
//        try (Connection conn = DbManager.getConnection();) {
//            PreparedStatement stmt1 = conn.prepareStatement(
//                    SQLStatement.LOAD_NOTIFY, ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_READ_ONLY);
//            stmt1.setString(1, "thong_bao");
//            ResultSet rs1 = stmt1.executeQuery();
//            String content = "";
//            try {
//                if (rs1.first()) {
//                    Object obj1 = rs1.getObject("value");
//                    if (obj1 != null) {
//                        content = obj1.toString();
//                    }
//                }
//            } finally {
//                rs1.close();
//                stmt1.close();
//            }
//            int Exp = Server.exp_server.isEmpty() ? 0 : Server.exp_server.get(0);
//            String title = String.join(", ", Server.title);
//            String exp = "";
//            Event.init();
//            Event event = Event.getEvent();
//            exp = "\n-Server hiện có " + +ServerManager.getNumberOnline() + " đang Online";
//            if (Exp > 1) { /// thông báo x2 kinh nhiệm
//                exp = "\n-Máy chủ hiện tại đang x" + Exp + " kinh nhiệm\n";
//               
//            }
//            if (event != null) {
//                exp += "\n- Sever Đang Diễn Ra Sự Kiện: " + (event_sv[Event.getEvent().getId()])+ "\n";
//            }
//            this.service.showAlert("Thông Báo", content + "\n" + exp);
//        } catch (Exception e) {
//
//            Log.logException("Load notifi error:", User.class, e);
//
//        }
//    }
    
    public void Activated (int user_id){
        try {
            DbManager.executeUpdate("UPDATE `users` SET `activated` = ? WHERE `id` = ? LIMIT 1;", 1, user_id);
        } catch (Exception e) {
            Log.logException("Error activating user with ID: " + user_id, this.getClass(), e);
        }
    }
    
    public void lock() {
        this.lock("");
    }

    public void lock(String message) {
        try {
            DbManager.executeUpdate("UPDATE `users` SET `status` = 0 WHERE `id` = ? LIMIT 1;", this.id);
            session.disconnect();
        } catch (Exception e) {
        }
    }
    // fix đổi lượng và band web
    public void lock(int hours) {
        try {
            DbManager.executeUpdate("UPDATE `users` SET `ban_until` = ? WHERE `id` = ? LIMIT 1;", new Timestamp(System.currentTimeMillis() + hours * 60 * 60 * 1000), this.id);
            session.disconnect();
        } catch (Exception e) {
        }
    }

    public void lock_min(int minute) {
        try {
            DbManager.executeUpdate("UPDATE `users` SET `ban_until` = ? WHERE `id` = ? LIMIT 1;", new Timestamp(System.currentTimeMillis() + minute * 60 * 1000L), this.id);
            session.disconnect();
        } catch (Exception e) {
        }
    }
        
    public void saveData() {
        if (isLoadFinish && !saving) {
            saving = true;
            try {
                JSONArray list = new JSONArray();
                for (String ip : IPAddress) {
                    list.add(ip);
                }
                JSONArray rewards = new JSONArray();
                for (int i = 0; i < 5; i++) {
                    rewards.add(levelRewards[i]);
                }
                String jList = list.toJSONString();
                String jRewards = rewards.toJSONString();

                String sql = "UPDATE `users` SET `luong` = ?, `online` = ?, `received_first_gift` = ?, " +
                             "`last_attendance_at` = ?, `ip_address` = ?, `level_reward` = ?, " +
                             "`activated` = ?, `maBaoVe` = ? WHERE `id` = ? LIMIT 1;";

                try (Connection conn = DbManager.getConnection();
                     PreparedStatement stmt = conn.prepareStatement(sql)) {

                    stmt.setInt(1, this.gold);
                    stmt.setInt(2, 0);
                    stmt.setInt(3, this.receivedFirstGift ? 1 : 0);
                    stmt.setLong(4, this.lastAttendance);
                    stmt.setString(5, jList);
                    stmt.setString(6, jRewards);
                    stmt.setInt(7, this.activated);
                    stmt.setInt(8, this.maBaoVe);
                    stmt.setInt(9, this.id);

                    stmt.executeUpdate();
                }
            } catch (Exception e) {
                Log.error("save data user (" + username + "): " + e.getMessage(), e);
            } finally {
                saving = false;
            }
        }
    }

    public void addGold(int gold) {
        long sum = (long) this.gold + (long) gold;
        int pre = this.gold;
        if (sum > 1500000000) {
            this.gold = 1500000000;
        } else {
            this.gold += gold;
        }
        if (this.gold < 0) {
            this.gold = 0;
        }
        gold = (this.gold - pre);// ttt
        service.addGold(gold);
    }

    public void cleanUp() {
        this.isCleaned = true;
        this.sltChar = null;
        this.chars = null;
        this.session = null;
        this.service = null;
        Log.debug("clean user " + this.username);
    }

    @Override
    public String toString() {
        JSONObject obj = new JSONObject();
        obj.put("luong", this.gold);
        obj.put("received_first_gift", this.receivedFirstGift ? 1 : 0);
        obj.put("last_attendance_at", this.lastAttendance);
        obj.put("id", this.id);
        return obj.toJSONString();
    }

    public void getRoles() {
        try (Connection conn = DbManager.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT `role_id` FROM `model_has_roles` WHERE `model_type` = ? AND `model_id` = ?");
            stmt.setString(1, "App\\Modules\\User\\Models\\User");
            stmt.setInt(2, this.id);
            ResultSet data = stmt.executeQuery();
            try {
                this.chars = new Vector<>();
                while (data.next()) {
                    int id = data.getInt("role_id");
                    roles.add(id);
                }
            } finally {
                data.close();
                stmt.close();
            }
        } catch (Exception ex) {
            Logger.getLogger(User.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void addLog(String name, String description) {
        try (Connection conn = DbManager.getConnection()) {

            PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO `user_logs`(`user_id`, `type`, `description`, `created_at`, `updated_at`) VALUES (?, ?, ?, ?, ?);");
            stmt.setInt(1, this.id);
            stmt.setInt(2, 1);
            stmt.setString(3, String.format("%s: %s", name, description));
            stmt.setTimestamp(4, new Timestamp(System.currentTimeMillis()));
            stmt.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
            stmt.executeUpdate();
            stmt.close();
        } catch (SQLException e) {
            Log.logException("add log err", User.class, e);
        }
    }

}
