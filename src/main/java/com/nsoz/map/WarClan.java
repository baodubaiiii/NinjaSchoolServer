package com.nsoz.map;

import com.nsoz.clan.Clan;
import com.nsoz.constants.ItemName;
import com.nsoz.event.Event;
import com.nsoz.event.KoroKing;
import com.nsoz.item.Item;
import com.nsoz.item.ItemFactory;
import com.nsoz.model.Char;
import com.nsoz.model.WarMember;
import com.nsoz.network.Service;
import com.nsoz.option.ItemOption;
import com.nsoz.server.GlobalService;
import com.nsoz.server.NinjaSchool;
import com.nsoz.server.Server;
import com.nsoz.util.Log;
import com.nsoz.util.NinjaUtils;
import org.jetbrains.annotations.Debug;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.logging.Level;
import java.util.logging.Logger;

public class WarClan {

    public int id;
    public int countDown;
    public int coinTotal;
    public String whiteName;
    public String blackName;
    public ArrayList<Char> allMembers;
    public ArrayList<Char> whiteMembers;
    public ArrayList<Char> blackMembers;
    public int whitePoint;
    public int blackPoint;
    public int whiteTurretKill;
    public int blackTurretKill;
    public int numberJoinedWhite;
    public int numberJoinedBlack;
    public ArrayList<WarMember> members;
    public long time;
    public int status;
    public Clan clan1;
    public Clan clan2;
    public boolean check = true;
    public boolean IsStart = false;
    public boolean isDatCuoc = false;
    public Map[] maps = new Map[7];

    public static HashMap<Integer, WarClan> clanWars = new HashMap();
    static int ids = 0;

    public ReadWriteLock lock = new ReentrantReadWriteLock();

    public static WarClan getWarClan(int idw) {
        if (clanWars.containsKey(idw)) {
            return clanWars.get(idw);
        }
        return null;
    }

    public void notify(String text) {
        GlobalService.getInstance().chat("Hệ Thống", text);
    }

    public WarClan() {
        this.id = ids;
        this.blackMembers = new ArrayList<>();
        this.whiteMembers = new ArrayList<>();
        this.members = new ArrayList<>();
        this.numberJoinedWhite = 0;
        this.numberJoinedBlack = 0;
        this.time = System.currentTimeMillis();
        this.whiteTurretKill = 0;
        this.blackTurretKill = 0;
        this.whitePoint = 0;
        this.blackPoint = 0;
        this.whiteName = "";
        this.blackName = "";
        this.countDown = 300;
        maps = new Map[]{new Map((short) 98), new Map((short) 104), new Map((short) 117), new Map((short) 120), new Map((short) 121), new Map((short) 122), new Map((short) 123), new Map((short) 124)};
        for (Map map : maps) {
            map.setWarClan(this);
            map.initZone(true);
        }
        clanWars.put(ids, this);
        ids++;
    }

    public Map getMap(int id) {
        for (int i = 0; i < maps.length; i++) {
            if (maps[i].id == id) {
                return maps[i];
            }
        }
        return null;
    }

    public void register() {
        this.status = 0;
    }

    public void viewTop(Char _char) {
        String info = "";
        int whitePointAdd = this.whiteTurretKill * 500;
        int blackPointAdd = this.blackTurretKill * 500;
        int whitePoint = this.whitePoint;
        if (whitePoint < 0) {
            whitePoint = 0;
        }
        int blackPoint = this.blackPoint;
        if (blackPoint < 0) {
            blackPoint = 0;
        }
        info += clan1.name + ": tích lũy " + whitePoint + " điểm\n";
        info += clan2.name + ": tích lũy " + blackPoint + " điểm";
        boolean reward = false;
        ArrayList<WarMember> list = new ArrayList<>();
        for (WarMember mem : this.members) {
            WarMember clone = mem.clone();
            if (clone.faction == 0) {
                clone.point += whitePointAdd - blackPointAdd;
            }
            if (clone.faction == 1) {
                clone.point += blackPointAdd - whitePointAdd;
            }
            if (clone.point < 0) {
                clone.point = 0;
            }
            list.add(clone);
        }
        _char.getService().reviewCT(info, reward);
    }

    public void finish(final byte type) {
        if (this.status == 2) {
            this.coinTotal = clan1.MoneyGTC;
            final int coin = this.coinTotal * 2 * 9 / 10;
            if (allMembers == null) {
                allMembers = new ArrayList<>();
            } else {
                allMembers.clear();
            }
            allMembers.addAll(blackMembers);
            allMembers.addAll(whiteMembers);
            if (type == -1) {
                clan1.addCoin(coin / 2);
                clan2.addCoin(coin / 2);
                for (final Char player : allMembers) {
                    if (player != null) {
                        player.serverMessage("Hai gia tộc hoà nhau và nhận lại " + coin + " xu gia tộc.");
                    }
                }
            } else if (type == 0) {
                clan1.addCoin(coin);
                for (final Char player : allMembers) {
                    if (player != null) {
                        player.serverMessage("Gia tộc " + clan1.name + " giành chiến thắng và nhận được " + coin + " xu gia tộc.");
                    }
                }
            } else if (type == 1) {
                clan2.addCoin(coin);
                for (final Char player : allMembers) {
                    if (player != null) {
                        player.serverMessage("Gia tộc " + clan2.name + " giành chiến thắng và nhận được " + coin + " xu gia tộc.");
                    }
                }

            }
        }
    }

    public void setMoney(int Money, Char pl) {
        if (pl.clan.typeGTC == 0) {
            clan1.MoneyGTC = Money;
        } else {
            clan2.MoneyGTC = Money;
        }
        if (clan1 != null && clan2 != null) {
            if (clan1.MoneyGTC == clan2.MoneyGTC) {
                clan1.addCoin(-clan1.MoneyGTC);
                clan2.addCoin(-clan1.MoneyGTC);
                WarClan.initWarClan(clan1, clan2);
                check = false;
                isDatCuoc = false;
            }
        }
    }

    public void end() {
        this.status = 2;
        lock.writeLock().lock();
        try {
            finishBasedOnPoints();
            clan1.typeGTC = clan2.typeGTC = clan1.idClanWar = clan2.idClanWar = -1;
            clan1.MoneyGTC = clan2.MoneyGTC = 0;
            relocateChars(whiteMembers);
            relocateChars(blackMembers);
            check = true;
            IsStart = false;
            for (int i = 0; i < maps.length; i++) {
            maps[i].close();
            maps[i] = null;
        }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void finishBasedOnPoints() {
        if (whitePoint == blackPoint) {
            this.finish((byte) (-1));
        } else if (whitePoint > blackPoint) {
            this.finish((byte) (0));
        } else {
            this.finish((byte) (1));
        }
    }

    private void relocateChars(ArrayList<Char> charList) {
        for (Char _char : charList) {
            try {
                _char.clan.idClanWar = -1;
                _char.warClanPoint = 0;
                _char.Clanfaction = -1;
                _char.setTypePk(Char.PK_NORMAL);
                short[] xy = NinjaUtils.getXY(72);
                _char.setXY(xy);
                _char.changeMap(72);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void addMember(Char _char) {
        lock.writeLock().lock();
        try {
            if (_char.Clanfaction == 0) {
                if (!this.whiteMembers.contains(_char)) {
                    this.whiteMembers.add(_char);
                }
            }
            if (_char.Clanfaction == 1) {
                if (!this.blackMembers.contains(_char)) {
                    this.blackMembers.add(_char);
                }
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void addTurretPoint(int faction) {
        if (faction == 0) {
            this.whiteTurretKill += 1;
        }
        if (faction == 1) {
            this.blackTurretKill += 1;
        }
    }

    public void addMember(WarMember mem) {
        lock.writeLock().lock();
        try {
            this.members.add(mem);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void removeMember(Char _char) {
        lock.writeLock().lock();
        try {
            if (_char.Clanfaction == 0) {
                this.whiteMembers.remove(_char);
            }
            if (_char.Clanfaction == 1) {
                this.blackMembers.remove(_char);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void startCounting() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                while (countDown > 0) {
                    try {
                        Thread.sleep(1000); // delay 1 giây
                        countDown--; // giảm biến đếm
                        if (status == 1) {
                            for (final WarMember member : members) {
                                Char player = Char.findCharByName(member.name);
                                if (player != null && player.zone.map.warClan != null) {
                                    player.getService().sendTimeInMap(countDown);
                                }
                            }
                        }
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        }).start();
    }

    public void start() {
        this.status = 1;
    }

    public static void initWarClan(Clan clanWhite, Clan clanBlack) {
        Runnable runnable = new Runnable() {
            public void run() {
                try {
                    WarClan war = getWarClan(clanBlack.idClanWar);
                    war.whiteName = clanWhite.name;
                    war.blackName = clanBlack.name;
                    war.notify("Gia tộc " + war.whiteName + " và gia tộc " + war.blackName + " đang bắt đầu cuộc chiến");
                    Char c1 = Char.findCharByName(clanWhite.main_name);
                    Char c2 = Char.findCharByName(clanBlack.main_name);
                    war.register();
                    war.countDown = 10;
                    war.startCounting();
                    if (c1 != null) {
                        goWarClan(c1, war);
                    }
                    if (c2 != null) {
                        goWarClan(c2, war);
                    }
                    Thread.sleep(war.countDown * 1000L);
                    war.countDown = 3600;
                    war.start();
                    Thread.sleep(war.countDown * 1000L);
                    war.end();
                } catch (InterruptedException ex) {
                    Logger.getLogger(WarClan.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        };
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        scheduler.scheduleAtFixedRate(runnable, 0, 1 * 24 * 60 * 60, TimeUnit.SECONDS);
    }

    public static void goWarClan(Char p, WarClan war) {
        p.isJoinWarClan = true;
        if (p.Clanfaction == 0) {
            p.setXY((short) 242, (short) 312);
            p.changeMap(98);
        } else if (p.Clanfaction == 1) {
            p.setXY((short) 245, (short) 236);
            p.changeMap(104);
        }
        war.addMember(p);
        p.member = p.getMemberWarClan();
        if (p.member == null) {
            p.member = p.createWarMember(p);
            war.addMember(p.member);
        }
    }

    public void cancel(Char _char) {
        Char c1 = Char.findCharByName(clan1.main_name);
        Char c2 = Char.findCharByName(clan2.main_name);
        if (c1 != null) {
            short[] xy = NinjaUtils.getXY((short) c1.mapBeforeEnterPB);
            c1.setXY(xy);
            c1.setTypePk((byte) -1);
            c1.changeMap(c1.mapBeforeEnterPB);
        }
        if (c2 != null) {
            short[] xy = NinjaUtils.getXY((short) c2.mapBeforeEnterPB);
            c2.setXY(xy);
            c2.setTypePk((byte) -1);
            c2.changeMap(c2.mapBeforeEnterPB);
        }
        clan1.typeGTC = clan2.typeGTC = clan1.idClanWar = clan2.idClanWar = -1;
        clan1.MoneyGTC = clan2.MoneyGTC = 0;
        if (_char != null) {
            clan1.getClanService().serverMessage("Gia tộc " + _char.clan.name + " đã hủy gia tộc chiến");
            clan2.getClanService().serverMessage("Gia tộc " + _char.clan.name + " đã hủy gia tộc chiến");
        } else {
            clan2.getClanService().serverMessage("Trận đấu bị huỷ bỏ");
        }
        clan1 = clan2 = null;
        IsStart = false;
        isDatCuoc = false;
        for (int i = 0; i < maps.length; i++) {
            maps[i].close();
            maps[i] = null;
        }
    }
}
