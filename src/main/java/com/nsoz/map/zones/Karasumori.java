package com.nsoz.map.zones;

import com.nsoz.constants.ItemName;
import com.nsoz.constants.MapName;
import com.nsoz.constants.MobName;
import com.nsoz.map.Map;
import com.nsoz.map.TileMap;
import com.nsoz.map.Waypoint;
import com.nsoz.mob.Mob;
import com.nsoz.mob.MobManager;
import com.nsoz.mob.MobTemplate;
import com.nsoz.model.Char;
import com.nsoz.server.GlobalService;
import com.nsoz.server.Server;
import com.nsoz.server.ServerManager;
import com.nsoz.util.Log;
import com.nsoz.util.NinjaUtils;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.jetbrains.annotations.NotNull;

public class Karasumori extends Zone {
    
    public static boolean isCreateMap;
    public static boolean isPickEggs;
    public static boolean isStart;
    public static boolean isEnd;
    public static int timeCountSecond;
    
    public static void createMap() {
        Server.bijuuMap[0] = new Map((short) 171);
        Server.bijuuMap[1] = new Map((short) 169);
        new Karasumori(0, Server.bijuuMap[0].tilemap, Server.bijuuMap[0]);
        for (int i = 0; i < 20; i++) {
            new Karasumori(i, Server.bijuuMap[1].tilemap, Server.bijuuMap[1]);
        }
        Zone z = Server.bijuuMap[1].getZoneById(0);
        MobTemplate mobTemplate = MobManager.getInstance().find(237);
        Mob mob = z.getMobFactory().createBoss((short) mobTemplate.getId(), mobTemplate.getHp(), mobTemplate.getLevel(), (short) 771, (short) 240);
        z.addMob(mob);
        setStatusMob(257, 0);
        setStatusMob(237, 1);
        isCreateMap = true;
        timeCountSecond = 900;
        new Thread(() -> {
            try {
                Thread.sleep(timeCountSecond * 1000);
                timeCountSecond = 3600;
                for (Map map : Server.bijuuMap) {
                    for (int i = 0; i < map.getZones().size(); i++) {
                        Zone zone = map.getZones().get(i);
                        if (zone != null) {
                            for (int k = zone.players.size() - 1; k >= 0; k--) {
                                Char player = zone.players.get(k);
                                if (player != null) {
                                    player.getService().sendTimeInMap(timeCountSecond);
                                }
                            }
                        }
                    }
                }
                isStart = true;
                Thread.sleep(timeCountSecond * 1000);
                isEnd = true;
                endMap();
            } catch (InterruptedException ex) {
            }
        }).start();
        new Thread(() -> {
            while (!isEnd) {
                try {
                    Thread.sleep(1000);
                    timeCountSecond--;
                } catch (InterruptedException ex) {
                }
            }
        }).start();
        GlobalService.getInstance().chat("Thông báo máy chủ", "Lối vào hang Karasukori đã mở.");
    }
    
    public static void timer(int hours, int minutes, int seconds) {
        LocalDateTime localNow = LocalDateTime.now();
        ZoneId currentZone = ZoneId.of("Asia/Ho_Chi_Minh");
        ZonedDateTime zonedNow = ZonedDateTime.of(localNow, currentZone);
        ZonedDateTime zonedNext5 = zonedNow.withHour(hours).withMinute(minutes).withSecond(seconds);
        if (zonedNow.compareTo(zonedNext5) > 0) {
            zonedNext5 = zonedNext5.plusDays(1);
        }

        Duration duration = Duration.between(zonedNow, zonedNext5);
        long initalDelay = duration.getSeconds();
        Runnable runnable = () -> {
            Karasumori.createMap();
        };
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        scheduler.scheduleAtFixedRate(runnable, initalDelay, 1 * 24 * 60 * 60, TimeUnit.SECONDS);
        Log.debug("BijuuHunt type: " + hours + "h" + minutes);
    }
    
    public static void endMap() {
        isCreateMap = false;
        isStart = false;
        isPickEggs = false;
        isEnd = false;
        timeCountSecond = 0;
        for (Map map : Server.bijuuMap) {
            for (int i = 0; i < map.getZones().size(); i++) {
                Zone zone = map.getZones().get(i);
                if (zone != null) {
                    for (int k = zone.players.size() - 1; k >= 0; k--) {
                        Char player = zone.players.get(k);
                        if (player != null) {
                            short[] xy = NinjaUtils.getXY(player.mapBeforeEnterPB);
                            player.setXY(xy[0], xy[1]);
                            player.changeMap(player.mapBeforeEnterPB);
                        }
                    }
                }
            }
        }
        for (int i = 0; i < Server.bijuuMap.length; i++) {
            Server.bijuuMap[i].close();
            Server.bijuuMap[i] = null;
        }
    }
    
    public static void sendMessage(String msg) {
        for (int i = 0; i < Server.bijuuMap[1].getZones().size(); i++) {
            Zone zone = Server.bijuuMap[1].getZones().get(i);
            if (zone != null) {
                for (int j = zone.players.size() - 1; j >= 0; j--) {
                    Char player = zone.players.get(i);
                    if (player != null) {
                        player.serverMessage(msg);
                    }
                }
            }
        }
        
    }
    
    public static int getZone(Char _char) {
        int zone;
        if (_char.level < 100) {
            zone = (byte) (Integer.parseInt(String.valueOf(_char.level).substring(0, 1)) - 4);
        } else {
            zone = (byte) (Integer.parseInt(String.valueOf(_char.level).substring(0, 2)) - 4);
        }
        if (!isPickEggs) {
            zone = 0;
        }
        return zone;
    }
    
    public static void joinMap(int mapId, int zoneId, Char _char) {
        for (Map bijuuMap : Server.bijuuMap) {
            if (bijuuMap.id == mapId) {
                bijuuMap.joinZone(_char, zoneId);
                break;
            }
        }
    }
    
    public static void changeZone() {
        Zone zone = Server.bijuuMap[1].getZoneById(0);
        if (zone != null) {
            for (int i = zone.players.size() - 1; i >= 0; i--) {
                Char _char = zone.players.get(i);
                if (_char != null) {
                    Server.bijuuMap[1].getZoneById(getZone(_char)).join(_char);
                }
            }
        }
    }
    
    public static boolean isHaveEgg(Char _char) {
        boolean isHave = false;
        for (int i = 0; i < _char.zone.monsters.size(); i++) {
            Mob m = _char.zone.monsters.get(i);
            if (m != null && m.template.id == MobName.TRUNG_VI_THU && !m.isDead && m._char != null && m._char.name.equals(_char.name)) {
                isHave = true;
                break;
            }
        }
        return isHave;
    }
    
    public static Mob getEgg(Char _char) {
        for (int i = 0; i < _char.zone.monsters.size(); i++) {
            Mob m = _char.zone.monsters.get(i);
            if (m != null && m.template.id == MobName.TRUNG_VI_THU && !m.isDead && m._char != null && m._char.name.equals(_char.name)) {
                return m;
            }
        }
        return null;
    }
    
    public static void setStatusMob(int mobId, int status) {
        for (int i = 0; i < Server.bijuuMap[1].getZones().size(); i++) {
            Zone zone = Server.bijuuMap[1].getZones().get(i);
            if (zone != null) {
                for (Mob m : zone.monsters) {
                    if (m != null && m.template.id == mobId) {
                        m.status = (byte) status;
                    }
                }
            }
        }
    }
    
    public static boolean collectEgg(Char _char, Mob mob) {
        boolean isCollect = false;
        Zone z = _char.zone;
        if (z != null && z.map.id == MapName.HANG_KARASUMORI_92 && mob.template.id == MobName.TRUNG_VI_THU) {
            if (mob.x + 100 > _char.x && mob.x - 100 < _char.x && mob.y + 50 > _char.y && mob.y - 50 < _char.y) {
                if (mob._char == null && !isHaveEgg(_char)) {
                    if (_char.getSlotNull() > 0) {
                        int index = _char.getIndexItemByIdInBag(ItemName.DAY_NENSHI);
                        if (index >= 0) {
                            mob._char = _char;
                            mob.timeWait = System.currentTimeMillis() + 10000L;
                            _char.removeItem(index, 1, true);
                            _char.getService().chat(_char.id, "Bắt đầu nhặt trứng");
                        } else {
                            _char.getService().chat(_char.id, "Không có dây nenshi");
                        }
                    } else {
                        _char.getService().chat(_char.id, "Hành trang không đủ chỗ trống");
                    }
                } else {
                    _char.getService().chat(_char.id, "Đang nhặt trứng. Vui lòng đợi 10s.");
                }
            } else {
                _char.getService().chat(_char.id, "Khoảng cách quá xa!");
            }
        }
        if (mob.template.id == MobName.TRUNG_VI_THU) {
            isCollect = true;
        }
        return isCollect;
    }
    
    public static void clearInfoPick(Char _char) {
        for (int i = 0; i < _char.zone.monsters.size(); i++) {
            Mob m = _char.zone.monsters.get(i);
            if (m != null && !m.isDead && m._char.name.equals(_char.name)) {
                m._char = null;
                m.timeWait = 0;
            }
        }
    }
    
    public Karasumori(int id, TileMap tilemap, Map map) {
        super(id, tilemap, map);
    }
    
    @Override
    public void requestChangeMap(@NotNull Char p) {
        Waypoint wp = tilemap.findWaypoint(p.x, p.y);
        if (wp == null) {
            return;
        }
        if (!isStart) {
            p.returnToPreviousPostion(() -> {
                p.serverDialog("Chưa đến giờ");
            });
            return;
        }
        int nextID = wp.next;
        p.setXY(wp.x, wp.y);
        p.isJoinBijuuHunt = true;
        p.changeMap(nextID);
    }
    
    @Override
    public void returnTownFromDead(@NotNull Char p) {
        int mapID = 171;
        short x = 120;
        short y = 384;
        p.isJoinBijuuHunt = true;
        p.setXY(x, y);
        p.changeMap(mapID);
    }
    
    @Override
    public void join(Char p) {
        super.join(p);
        p.setTypePk(Char.PK_NORMAL);
        getService().changePk(p);
        p.getService().sendTimeInMap(timeCountSecond);
    }
}
