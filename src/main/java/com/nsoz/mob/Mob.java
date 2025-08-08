package com.nsoz.mob;

import com.nsoz.clan.Clan;
import java.io.IOException;
import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import com.nsoz.server.SpawnBossManager;
import org.jetbrains.annotations.NotNull;
import com.nsoz.constants.ItemName;
import com.nsoz.constants.MapName;
import com.nsoz.constants.MobName;
import com.nsoz.constants.TaskName;
import com.nsoz.convert.Converter;
import com.nsoz.effect.Effect;
import com.nsoz.event.Event;
import com.nsoz.event.Halloween;
import com.nsoz.event.KoroKing;
import com.nsoz.event.Noel;
import com.nsoz.item.Item;
import com.nsoz.item.ItemFactory;
import com.nsoz.lib.RandomCollection;
import com.nsoz.map.item.ItemMap;
import com.nsoz.map.item.ItemMapFactory;
import com.nsoz.map.world.Territory;
import com.nsoz.map.zones.Karasumori;
import com.nsoz.map.zones.Zone;
import com.nsoz.model.Char;
import com.nsoz.model.Figurehead;
import com.nsoz.model.RandomItem;
import com.nsoz.network.Service;
import com.nsoz.party.Group;
import com.nsoz.server.GlobalService;
import com.nsoz.server.Server;
import com.nsoz.server.ServerManager;
import com.nsoz.server.SpawnBossManager;
import com.nsoz.store.ItemStore;
import com.nsoz.store.StoreManager;
import com.nsoz.task.GloryTask;
import com.nsoz.task.TaskOrder;
import com.nsoz.util.Log;
import com.nsoz.util.NinjaUtils;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Mob {

    public static final byte YEN = 0;
    public static final byte ITEM = 1;
    public static final byte ITEM_TASK = 2;
    public static final byte SUSHI = 3;
    public static final byte BOSS = 4;
    public static final byte EQUIP = 5;
    public static final byte LANG_CO = 6;
    public static final byte VDMQ = 8;
    public static final byte EVENT = 7;
    public static final byte LANG_TRUYEN_THUYET = 9;
    public static final byte CHIEN_TRUONG = 10;
    public static final byte CHIA_KHOA_CO_QUAN = 11;
    public static final byte LAM_THAO_DUOC = 12;
    public static final byte BOSS_LDGT = 13;
    public static final byte LANH_DIA_GIA_TOC = 14;
    public static final byte BI_MA = 15;
    public static final byte HANG_VI_THU = 16;
    public static final byte LOAN_DAU = 17;
    
    public static final byte VKHD3x = 17; // ecuong fix
    public static final byte VKBOSS = 18; // ecuong fix
    public static final byte SVCBOSS = 19; // ecuong fix
    public static final byte MAP_BOSS_EVENT = 20; // ecuong fix
    public static final byte OAN_HON_EVENT = 21; // ecuong fix
    public static final byte LUONG = 22; // ecuong fix
    public static final byte PHIEU_MAY_MAN = 23;
    public static final byte PHAN_THAN_LENH = 24;
    public static final byte BOSS_VDMQ = 25;
    public static final byte BOSS_VDMQ_RBN = 26;
    public static final byte BOSS_LANG_CO_TTTS = 27;
    public static final byte BOSS_LANG_CO_TTTT = 28;
    public static final byte BOSS_LANG_CO_CTT = 29;
    public static final byte BOSS_COHON = 30;
    public static final byte DA_9 = 31;
        
    public int id;
    public boolean isDisable;
    public boolean isDontMove;
    public boolean isFire;
    public boolean isIce;
    public boolean isWind;
    public byte sys;
    public int hp;
    public int maxHP;
    public int originalHp;
    public short level;
    public short x;
    public short y;
    String name;
    public MobTemplate template;
    public byte status;
    public byte levelBoss;
    public boolean isBoss;
    public long lastTimeAttack;
    public long attackDelay = 3000;
    public int recoveryTimeCount;
    public Vector<Integer> chars;
    public boolean isDead;
    public int damageOnPlayer, damageOnPlayer2;
    public int damageOnMob, damageOnMob2;
    @Setter
    public Zone zone;
    public ItemMap itemMap;
    public boolean isBusyAttackSokeOne;
    public boolean isCantRespawn;
    @Setter
    @Getter
    private boolean isBeast;
    @Setter
    public Service service;
    //Bijuu150k
    public Char _char;
    public long timeWait;

    public Lock lock = new ReentrantLock();

    public Hashtable<Byte, Effect> effects = new Hashtable<>();
    
    @NotNull
    private final HashMap<@NotNull Char, @NotNull Integer> nFight; // fix dame boss
    private final HashMap<@NotNull String, @NotNull Integer> nFightGiaToc; // fix dame boss

    public Mob(short templateId, boolean isBoss) {
        this.id = -1;
        this.template = MobManager.getInstance().find(templateId);
        this.isBoss = isBoss;
        this.hp = 0;
        this.maxHP = 0;
        this.isDisable = false;
        this.isDontMove = false;
        this.isFire = false;
        this.isIce = false;
        this.isWind = false;
        this.sys = 1;
        this.status = 4;
        this.levelBoss = 0;
        this.zone = null;
        this.nFight = new HashMap<>(); // fix dame boss
        nFightGiaToc = new HashMap<>();
    }
    
    public Mob(int id, short templateId, int hp, short level, short x, short y, boolean isBeast, boolean isBoss) {
        this.id = id;
        this.template = MobManager.getInstance().find(templateId);
        this.originalHp = hp;
        this.level = level;
        this.x = x;
        this.y = y;
        this.isDisable = false;
        this.isDontMove = false;
        this.status = 5;
        this.isBoss = isBoss;
        this.levelBoss = 0;
        this.isFire = this.isIce = this.isWind = false;
        this.isDead = false;
        this.nFight = new HashMap<>(); // fix dame boss
                nFightGiaToc = new HashMap<>();

        this.chars = new Vector<>();
        setBeast(isBeast);
        setClass();
        if (templateId == MobName.HEO_RUNG || templateId == MobName.HEO_MOI || zone.tilemap.isThatThuAi()) {
            this.isCantRespawn = true;
        }
        setLevelBoss();
        setHP();
        setDamage();

    }

    public Mob(int id, short templateId, int hp, short level, short x, short y, boolean isBeast, boolean isBoss,
            Zone zone) {
        this.id = id;
        this.template = MobManager.getInstance().find(templateId);
        this.originalHp = hp;
        this.level = level;
        this.x = x;
        this.y = y;
        this.isDisable = false;
        this.isDontMove = false;
        this.status = 5;
        this.isBoss = isBoss;
        this.levelBoss = 0;
        this.isFire = this.isIce = this.isWind = false;
        this.isDead = false;
        this.nFight = new HashMap<>(); // fix dame boss
                nFightGiaToc = new HashMap<>();

        this.chars = new Vector<>();
        setZone(zone);
        setBeast(isBeast);
        setClass();
        if (templateId == MobName.HEO_RUNG || templateId == MobName.HEO_MOI || zone.tilemap.isThatThuAi()) {
            this.isCantRespawn = true;
        }
        setLevelBoss();
        setHP();
        setDamage();
    }

    public void setClass() {
        this.sys = (byte) NinjaUtils.nextInt(1, 3);
    }

    public void setLevelBoss() {
        if (template.id == MobName.HEO_RUNG || template.id == MobName.HEO_MOI) {
            this.levelBoss = 2;
        } else if (template.id == MobName.MOC_NHAN) {
            this.levelBoss = 0;
        } else if (zone.tilemap.isDungeo()) {
            this.levelBoss = 0;
            if (zone.tilemap.id == 116) {
                if (this.id == 82 || this.id == 85) {
                    this.levelBoss = 1;
                }
            } else {
                if (template.id == MobName.NINJA_HAC_AM || template.id == MobName.THIEN_VUONG
                        || template.id == MobName.NGAN_LANG_VUONG) {
                    this.levelBoss = 2;
                }
            }
        } else if (zone.tilemap.isDungeoClan()) {
            this.levelBoss = 0;
            if (this.template.id == MobName.BAO_QUAN) {
                this.levelBoss = 2;
            }
        } else if (zone.tilemap.id == MapName.DIA_DAO_CHIKATOYA || zone.tilemap.id == MapName.THAT_THU_AI) {
            this.levelBoss = 0;
        } else {
            if (this.levelBoss == 3) {
                return;
            }
            if (isBeast) {
                this.levelBoss = 3;
            } else if (zone.numberChief < 1 && NinjaUtils.nextInt(150) == 1 && this.level >= 10 && !this.isBoss) {
                this.levelBoss = 2;
                zone.numberChief++;
            } else if (zone.numberElitez < 2 && NinjaUtils.nextInt(100) == 1 && this.level >= 10 && !this.isBoss) {
                this.levelBoss = 1;
                zone.numberElitez++;
            } else {
                this.levelBoss = 0;
            }
        }
    }

    // dame boss
    public void setDamage() {
        this.damageOnPlayer = (int) (this.level + (Math.pow(this.level, 2) / 5));
        if (this.isBoss) {
            this.damageOnPlayer *= 20;
        } else if (this.levelBoss == 1) {
            this.damageOnPlayer *= 2;
        } else if (this.levelBoss == 2) {
            this.damageOnPlayer *= 3;
        }
        if (this.template.id == MobName.TU_HA_MA_THAN || this.template.id == MobName.TUONG_GIAC || this.template.id == MobName.MY_HAU_VUONG) {
            this.damageOnPlayer = this.damageOnPlayer / 100 * 5;
        }
        this.damageOnPlayer2 = this.damageOnPlayer - this.damageOnPlayer / 10;
    }
 
    public void setHP() {
        if (this.levelBoss == 1) {
            this.hp = this.maxHP = this.originalHp * 10;
        } else if (this.levelBoss == 2) {
            this.hp = this.maxHP = this.originalHp * 100;
        } else if (this.levelBoss == 3) {
            this.hp = this.maxHP = this.originalHp * 200;
        } else {
            this.hp = this.maxHP = this.originalHp;
        }
        if (template.id == MobName.HEO_RUNG || template.id == MobName.HEO_MOI) {
            this.hp = this.maxHP = this.originalHp;
        }
        if (this.maxHP < 0) {
            this.hp = this.maxHP = Integer.MAX_VALUE;
        }
    }

    public void recovery() {
        this.itemMap = null;
        this.isDead = false;
        setClass();
        setLevelBoss();
        setHP();
        setDamage();
        this.status = 5;
        this.isFire = false;
        this.isIce = false;
        this.isWind = false;
        this.isDontMove = false;
        this.isDisable = false;
        this.effects.clear();
        this.ClearFight(); // fix dame boss
    }

    public void die() {
        switch (this.levelBoss) {
            case 3:
                break;
            case 2:
                zone.numberChief--;
                break;
            case 1:
                zone.numberElitez--;
                break;
            default:
                break;
        }
        if (zone.numberChief < 0) {
            zone.numberChief = 0;
        }
        if (zone.numberElitez < 0) {
            zone.numberElitez = 0;
        }
        this.hp = 0;
        this.status = 0;
        this.recoveryTimeCount = 12;
        if (isBeast) {
            this.recoveryTimeCount = 300;
        }
        if (this.zone.tilemap.isChienTruong()) {
            this.recoveryTimeCount = 300;
            if (this.template.id == MobName.BACH_LONG_TRU || this.template.id == MobName.HAC_LONG_TRU) {
                this.recoveryTimeCount += 300;
            }
        } else if (this.zone.tilemap.isGTC()) {
            this.recoveryTimeCount += 9000;
        } else if (this.template.id == MobName.HOP_BI_AN) {
            this.recoveryTimeCount = 65;
        } else if (this.template.id == MobName.NGUOI_TUYET || this.template.id == MobName.CHUOT_CANH_TY) {
            this.recoveryTimeCount = 900;
        }
        this.isDead = true;
        this.chars.clear();
    }

    public int randomItemID() {
        int itemID = RandomItem.ITEM.next();
        if (!isBoss && isStone(itemID)) {
            itemID = getStoneByLevel(this.level);
        }
        if (isHP(itemID)) {
            itemID = getHpByLevel(this.level);
        }
        if (isMP(itemID)) {
            itemID = getMpByLevel(this.level);
        }
        return itemID;
    }

    private boolean isStone(int itemID) {
        return itemID == ItemName.DA_CAP_1 || itemID == ItemName.DA_CAP_2 || itemID == ItemName.DA_CAP_3 ||
               itemID == ItemName.DA_CAP_4 || itemID == ItemName.DA_CAP_5 || itemID == ItemName.DA_CAP_6;
    }

    private int getStoneByLevel(int level) {
        List<Integer> stoneList = new ArrayList<>();
        if (level <= 10) {
            stoneList.add(ItemName.DA_CAP_1);
            stoneList.add(ItemName.DA_CAP_2);
        } else if (level <= 20) {
            stoneList.add(ItemName.DA_CAP_1);
            stoneList.add(ItemName.DA_CAP_2);
            stoneList.add(ItemName.DA_CAP_3);
        } else if (level <= 30) {
            stoneList.add(ItemName.DA_CAP_2);
            stoneList.add(ItemName.DA_CAP_3);
            stoneList.add(ItemName.DA_CAP_4);
        } else if (level <= 40) {
            stoneList.add(ItemName.DA_CAP_3);
            stoneList.add(ItemName.DA_CAP_4);
        } else if (level <= 50) {
            stoneList.add(ItemName.DA_CAP_3);
            stoneList.add(ItemName.DA_CAP_4);
            stoneList.add(ItemName.DA_CAP_5);
        } else {
            stoneList.add(ItemName.DA_CAP_4);
            stoneList.add(ItemName.DA_CAP_5);
            stoneList.add(ItemName.DA_CAP_6);
        }
        return stoneList.get(NinjaUtils.nextInt(stoneList.size()));
    }

    private boolean isHP(int itemID) {
        return itemID == ItemName.BINH_HP_CUC_TIEU || itemID == ItemName.BINH_HP_TIEU ||
               itemID == ItemName.BINH_HP_VUA || itemID == ItemName.BINH_HP_LON ||
               itemID == ItemName.BINH_HP_CUC_LON || itemID == ItemName.BINH_HP_CAO_CAP;
    }

    private int getHpByLevel(int level) {
        if (level < 10) return ItemName.BINH_HP_CUC_TIEU;
        if (level < 30) return ItemName.BINH_HP_TIEU;
        if (level < 40) return ItemName.BINH_HP_VUA;
        if (level < 70) return ItemName.BINH_HP_LON;
        if (level < 90) return ItemName.BINH_HP_CUC_LON;
        return ItemName.BINH_HP_CAO_CAP;
    }

    private boolean isMP(int itemID) {
        return itemID == ItemName.BINH_MP_CUC_TIEU || itemID == ItemName.BINH_MP_TIEU ||
               itemID == ItemName.BINH_MP_VUA || itemID == ItemName.BINH_MP_LON ||
               itemID == ItemName.BINH_MP_CUC_LON || itemID == ItemName.BINH_MP_CAO_CAP;
    }

    private int getMpByLevel(int level) {
        if (level < 10) return ItemName.BINH_MP_CUC_TIEU;
        if (level < 30) return ItemName.BINH_MP_TIEU;
        if (level < 40) return ItemName.BINH_MP_VUA;
        if (level < 70) return ItemName.BINH_MP_LON;
        if (level < 90) return ItemName.BINH_MP_CUC_LON;
        return ItemName.BINH_MP_CAO_CAP;
    }

    public void dropItem(Char owner, byte type, Char master) {
        try {
            if (zone.getNumberItem() > 100) {
                return;
            }
            if (NinjaUtils.nextInt(100) >= 20) {
            return;
        }

        if (NinjaUtils.nextInt(100) < 10) {
            type = ITEM;
        }
            Item finalItem = null; 
            int itemId = -1;
            Item converterItem = null;
            if (type == ITEM) {
                itemId = randomItemID();
            } else if (type == LANG_CO) {
                if (Server.svip.contains(name)) {
                    itemId = RandomItem.LANG_CO.next() / 5; // 20%
                } else if (Server.vvip.contains(name)) {
                    itemId = RandomItem.LANG_CO.next() / 10; // 10%
                } else if (Server.vip.contains(name)) {
                    itemId = RandomItem.LANG_CO.next() / 20; // 5%
                } else {
                    itemId = RandomItem.LANG_CO.next();
                }
                if (this.levelBoss == 1 && NinjaUtils.nextInt(1000) == 0) {
                    itemId = ItemName.HARLEY_DAVIDSON;
                }
            } else if (type == LANG_TRUYEN_THUYET) {
                itemId = RandomItem.LANG_TRUYEN_THUYET.next();
                if (this.levelBoss == 1 && NinjaUtils.nextInt(1000) == 0) {
                    itemId = ItemName.HARLEY_DAVIDSON;
                }
            } else if (type == VDMQ) {
                if (owner.user.activated == 0) {
                    return;
                }
                if (owner.level < 90) {
                    return;
                }
                itemId = RandomItem.VDMQ.next();
                if (itemId == ItemName.PHAN_THAN_LENH && this.level < 90) {
                    return;
                }
            } else if (type == VKHD3x) {
                short[] arid = new short[]{96, 101, 106, 111, 116, 121};
                int levelMin = this.level / 10 * 10;
                int levelMax = levelMin + 9;
                if (levelMax > 90) {
                    levelMax = 89;
                }
                List<ItemStore> list = StoreManager.getInstance().getListEquipmentWithLevelRange(levelMin, levelMax);
                if (list.isEmpty()) {
                    return;
                }
                int rd = NinjaUtils.nextInt(list.size());
                ItemStore itemStore = list.get(rd);
                if (itemStore == null) {
                    return;
                }
                converterItem = Converter.getInstance().toItem(itemStore, Converter.MAX_OPTION);
            } else if (type == VKBOSS) {
                short[] arid = new short[]{
                    94, 95, 96, 97, 98, 99, 100, 101, 102, 103, 104, 105,
                    106, 107, 108, 109, 110, 111, 112, 113, 114, 115, 116, 117,
                    118, 119, 120, 121, 122, 123, 331, 332, 333, 334, 335, 336,
                    369, 370, 371, 372, 373, 374, 506, 507, 508, 509, 510, 511
                };
                int levelMin = 10;
                int levelMax = 80;
                List<ItemStore> list = StoreManager.getInstance().getListEquipmentWithLevelRange(levelMin, levelMax);
                if (list.isEmpty()) {
                    return;
                }
                int rd = NinjaUtils.nextInt(list.size());
                ItemStore itemStore = list.get(rd);
                if (itemStore == null) {
                    return;
                }
                converterItem = Converter.getInstance().toItem(itemStore, Converter.RANDOM_OPTION);
            } else if (zone.map.id == 169) {
                itemId = RandomItem.HANG_VI_THU.next();
            } else if (type == LANH_DIA_GIA_TOC) {
                itemId = RandomItem.LANH_DIA_GIA_TOC.next();
            } else if (type == BOSS_LDGT) {
                itemId = RandomItem.BOSS_LDGT.next();
            } else if (type == CHIEN_TRUONG) {
                itemId = 846;
            } else if (type == CHIA_KHOA_CO_QUAN) {
                itemId = ItemName.CHIA_KHOA_LANH_DIA_GIA_TOC;
            } else if (type == LAM_THAO_DUOC) {
                itemId = ItemName.LAM_THAO_DUOC;
            } else if (type == YEN) {
                if (!isBoss && this.levelBoss != 1 && this.levelBoss != 2 &&
                    Math.abs(owner.level - (int) this.level) > 7) {
                    return;
                }
                if (!isBoss && zone.tilemap.isDungeo9x()) {
                    return;
                }
                itemId = ItemName.YEN;
            } else if (type == ITEM_TASK) {
                itemId = owner.getIdItemTask(template.id);
                if (itemId == -1) {
                    return;
                }
            } else if (type == EVENT) {
                if (this.level < 60) { 
                    return;
                }
                itemId = Event.getEvent().randomItemID();
                if (itemId == -1) {
                    return;
                }
            } else if (type == BI_MA) {
                Halloween halloween = (Halloween) Event.getEvent();
                itemId = halloween.randomItemID2();
            } else if (type == SUSHI) {
                itemId = ItemName.SUSHI;
            } else if (type == BOSS) {
                if (zone.map.id == 167) {
                    itemId = RandomItem.BOSS_LDGT.next();
                } else if (zone.map.id >= 162) {
                    itemId = RandomItem.BOSS_LANG_TRUYEN_THUYET.next();
                } else if (zone.map.id == MapName.DONG_HACHI 
                        || zone.map.id == MapName.KY_TUC_XA_HARUNA 
                        || zone.map.id == MapName.SONG_BANG_YAMATO) {
                    itemId = RandomItem.BOSS_LANG_TRUYEN_THUYET.next();
                } else {
                    itemId = RandomItem.BOSS.next();
                }
            } else if (type == BOSS_VDMQ) {
                itemId = RandomItem.BOSS_VDMQ.next();
            }
//            else if (type == BOSS_LOANDAU) {
//                itemId = RandomItem.BOSS_LOANDAU.next();
//            } 
            else if (type == BOSS_LANG_CO_TTTS) {
                itemId = RandomItem.BOSS_LANG_CO.next();
            } else if (type == DA_9) {
                itemId = ItemName.DA_CAP_9;
            } else if (type == EQUIP) {
                int levelMin = this.level / 10 * 10;
                int levelMax = levelMin + 9;
                List<ItemStore> list = StoreManager.getInstance().getListEquipmentWithLevelRange(levelMin, levelMax);
                if (list.isEmpty()) {
                    return;
                }
                int rd = NinjaUtils.nextInt(list.size());
                ItemStore itemStore = list.get(rd);
                if (itemStore == null) {
                    return;
                }
                converterItem = Converter.getInstance().toItem(itemStore, Converter.RANDOM_OPTION);
                int n = NinjaUtils.nextInt(converterItem.options.size() - 1);
                for (int i = 0; i < n; i++) {
                    int index = NinjaUtils.nextInt(converterItem.options.size());
                    converterItem.options.remove(index);
                }
                if (n > 0) {
                    converterItem.yen = 5;
                }
            }
            if (converterItem != null) {
                finalItem = converterItem;
            } else {
                if (itemId == -1) {
                    return;
                }
                finalItem = ItemFactory.getInstance().newItem(itemId);
            }
            if (finalItem == null) {
                return;
            }
            if (finalItem.id < 12 && !this.isBoss && this.levelBoss == 0) {
                finalItem.isLock = true;
            }
            if (finalItem.template.type == 25) {
                finalItem.isLock = true;
            }

            if (finalItem.id == ItemName.SUSHI) {
                if (owner.selectedSkill != null) {
                    finalItem.setQuantity(owner.selectedSkill.options[0].param);
                }
            } else if (finalItem.id == ItemName.YEN) {
                if (type == LANG_CO) {
                    finalItem.setQuantity(10000);
                } else if (this.zone.tilemap.isDungeo9x()) {
                    finalItem.setQuantity(50000);
                } else {
                    finalItem.setQuantity(NinjaUtils.nextInt(this.level * 15, (this.level + 10) * 15));
                }
                if (this.isBoss) {
                } else if (this.levelBoss == 1) {
                    finalItem.setQuantity(finalItem.getQuantity() * 20);
                } else if (this.levelBoss == 2) {
                    finalItem.setQuantity(finalItem.getQuantity() * 30);
                }
                if (!this.isBoss && type != LANG_CO) {
                    if (owner != null) {
                        owner.addYen(finalItem.getQuantity());
                        owner.serverMessage("Bạn nhận được " + finalItem.getQuantity() + " yên.");
                        if (owner.gloryTask != null && owner.gloryTask.type == GloryTask.NHAT_YEN) {
                            owner.gloryTask.updateProgress(finalItem.getQuantity());
                        }
                        return;
                    }
                }
            } else if (finalItem.id == ItemName.PHIEU_MAY_MAN) {
                if (this.zone.tilemap.isVDMQ()) {
                    finalItem.setQuantity(30);
                } else {
                    finalItem.setQuantity(20);
                }
                finalItem.expire = -1;
            } else if (finalItem.id == ItemName.LONG_KHI) {
                finalItem.setQuantity(NinjaUtils.nextInt(10, 50));
                finalItem.expire = -1;
            } else if (finalItem.id == ItemName.SON_TINH || finalItem.id == ItemName.THUY_TINH) {
                finalItem.expire = System.currentTimeMillis() + (86400000L * 5);
            } else {
                finalItem.setQuantity(1);
            }
            if ((type == EVENT || type == BI_MA) && owner != null) {
                if (owner.getSlotNull() > 0) {
                    owner.addItemToBag(finalItem);
                    return;
                }
            }
            if (type == VKBOSS) {
                finalItem.next((byte) NinjaUtils.nextInt(0, 10));
                finalItem.isLock = false;
            }
            finalItem.expire = -1;
            if (type == CHIA_KHOA_CO_QUAN || type == LAM_THAO_DUOC) {
                finalItem.expire = System.currentTimeMillis() + (600000L * 3);
            }
            short dropX = this.x;
            short dropY = this.y;
            if (type != SUSHI) {
                dropX = (short) NinjaUtils.nextInt(this.x - 20, this.x + 20);
            }
            if (dropX < 50) {
                dropX = 50;
            } else {
                int maxX = zone.tilemap.tmw * 24;
                if (dropX > maxX) {
                    dropX = (short) (maxX - 50);
                }
            }
            dropY = zone.tilemap.collisionY(dropX, (short) (this.y / 24 * 24));
            ItemMap itemMap = ItemMapFactory.getInstance().builder()
                    .id(zone.numberDropItem++)
                    .x(dropX)
                    .y(dropY)
                    .build();

            if (master != null) {
                itemMap.setOwnerID(master.id);
            } else {
                itemMap.setOwnerID(-1);
            }
            if (type == BOSS_LDGT) {
                itemMap.setOwnerID(-1);
            }
            itemMap.setItem(finalItem);
            zone.addItemMap(itemMap);
            if (type == SUSHI || type == ITEM_TASK) {
                this.itemMap = itemMap;
            } else {
                zone.getService().addItemMap(itemMap);
            }
        } catch (Exception e) {
            Log.error("mob drop item err", e);
        }
    }

    private void attack() {
        Figurehead[] buNhins = zone.getBuNhins();
        for (int j = 0; j < buNhins.length; j++) {
            Figurehead buNhin = buNhins[j];
            int distance = NinjaUtils.getDistance(this.x, this.y, buNhin.x, buNhin.y);
            if ((this.isBoss && distance > 300) || (!this.isBoss && distance > 300)) {
                continue;
            }
            zone.getService().npcAttackBuNhin(this, j);
            return;
        }
        Vector<Char> list = new Vector<Char>();
        Vector<Char> chars = getChars();
        for (Char _char : chars) {
            if (_char.isCleaned) {
                continue;
            }
            if (_char.isInvisible()) {
                continue;
            }
            if (_char.isNhanBan) {
                continue;
            }
            if (_char.isModeCreate) {
                continue;
            }
            int distance = NinjaUtils.getDistance(this.x, this.y, _char.x, _char.y);
            if ((this.isBoss && distance > 600) || (!this.isBoss && distance > 300)) {
                continue;
            }
            list.add(_char);
        }
        if (list.isEmpty()) {
            return;
        }
        int rand = NinjaUtils.nextInt(list.size());
        Char pl = list.get(rand);
        attack(pl, null);
    }

    // dame quái bắn
    public void attack(Char pl, Char owner) {
        if (pl != null && !pl.isDead) {
            pl.lock.lock();
            try {
                boolean isMobMe = (owner != null);
                int dameHp = NinjaUtils.nextInt(this.damageOnPlayer2, this.damageOnPlayer) * 2; // Tăng Dame Quái Thường

//                int dameHp = NinjaUtils.nextInt(this.damageOnPlayer2, this.damageOnPlayer);
                if (!isMobMe) {
                    if (zone.tilemap.isDungeo()) {
                        dameHp *= 2;
                    } else if (zone.tilemap.isDungeoClan()) {
                        dameHp = pl.hp * 80 / 100;
                        if (this.isBoss) {
                            dameHp *= 20;
                        } else if (this.levelBoss == 1) {
                            dameHp *= 4;
                        } else if (this.levelBoss == 2) {
                            dameHp *= 6;
                        }
                    } else if (zone.tilemap.isDauTruong() || zone.tilemap.isLoiDai() || zone.tilemap.isMonPhai()) {
                        dameHp = dameHp * 10 / 100;
                    } else if (zone.tilemap.isLangCo() || zone.tilemap.isFujukaSanctuary() || zone.tilemap.isLangTruyenThuyet()) {
                        dameHp = dameHp * 4; // dame quái làng cổ
                    } else if (zone.tilemap.isVDMQ()) {
                        dameHp = dameHp * 2; // dame quái vdmq
                    }
                }
                dameHp -= pl.dameDown;
                if (pl.isReductionDame) {
                    dameHp -= dameHp * pl.options[136] / 100;
                }
                switch (sys) {
                    case 1:
                        dameHp -= dameHp * pl.options[127] / 100;
                        dameHp -= pl.resFire;
                        dameHp -= pl.options[48];
                        break;

                    case 2:
                        dameHp -= dameHp * pl.options[130] / 100;
                        dameHp -= pl.resIce;
                        dameHp -= pl.options[49];
                        break;

                    case 3:
                        dameHp -= dameHp * pl.options[131] / 100;
                        dameHp -= pl.resWind;
                        dameHp -= pl.options[50];
                        break;
                }

                Effect eff2 = pl.getEm().findByID((byte) 37);
                if (eff2 != null) {
                    dameHp -= dameHp * eff2.param / 100;
                }
                if (pl.isFire) {
                    dameHp += dameHp;
                }
                int level = this.level;
                // level = this.level > 0 ? this.level : 1;
                int exactly = NinjaUtils.nextInt((level * 10) + 100);
                int miss = NinjaUtils.nextInt(pl.miss + 100);
                boolean isMiss = exactly < miss;
                if (!isMobMe) {
                    if (zone.tilemap.isDungeoClan()) {
                        int effectId = -1;
                        int downTimeEffectId = -1;
                        int randEffectId = NinjaUtils.nextInt(3);
                        if (zone.tilemap.id == 84 || ((zone.tilemap.id == 90 || zone.tilemap.id == 167) && randEffectId == 1)) {
                            effectId = 5;
                            downTimeEffectId = 40;
                        } else if (zone.tilemap.id == 85 || ((zone.tilemap.id == 90 || zone.tilemap.id == 167) && randEffectId == 2)) {
                            effectId = 7;
                            downTimeEffectId = 42;
                        } else if (zone.tilemap.id == 86 || ((zone.tilemap.id == 90 || zone.tilemap.id == 167) && randEffectId == 3)) {
                            effectId = 6;
                            downTimeEffectId = 41;
                        }

                        int randEffect = NinjaUtils.nextInt(100);
                        if (effectId != -1 && downTimeEffectId != -1 && (randEffect < 10 || (randEffect < 50 && zone.tilemap.id == 90) || (randEffect < 20 && zone.tilemap.id == 167))) {
                            Effect eff = new Effect(effectId, 3000, 0);
                            eff.addTime(-pl.options[downTimeEffectId] * 1000);
                            pl.getEm().setEffect(eff);
                        }
                    }
                }

                if (pl.isMiss) {
                    isMiss = true;
                }
                if (isMiss) {
                    dameHp = -1;
                } else {
                    if (dameHp <= 0) {
                        dameHp = 1;
                    }
                }
                int dameMp = 0;
                if (pl.isShieldMana) {
                    Effect eff = pl.getEm().findByType((byte) 6);
                    if (eff != null) {
                        if ((pl.mp * 100 / pl.maxMP) >= 10) {
                            dameMp = dameHp * eff.param / 100;
                            dameHp -= dameMp;
                            pl.addMp(-dameMp);
                        }
                    }
                }
                if ((pl.taskId == TaskName.NV_LAY_NUOC_HANG_SAU || pl.taskId == TaskName.NV_LAY_NUOC_HANG_SAU || pl.taskId == TaskName.NV_HAI_NAM) && pl.isCatchItem) {
                    pl.isFailure = true;
                }
                if (isMobMe) {

                    if (dameHp > 0) {
                        owner.zone.getService().mobMeAttack(owner, pl);

                        owner.zone.getService().attackCharacter(dameHp, dameMp, pl);
                    }
                } else {
                    attack(pl, dameHp, dameMp);
                }
                dameHp = dameHp - dameHp * 80 / 100;

                if (dameHp < 0) {
                    dameHp = -1;
                }
                if (dameHp > 0) {
                    pl.addHp(-dameHp);
                    if (pl.hp <= 0) {
                        pl.startDie();
                    }
                }

            } finally {
                pl.lock.unlock();
            }
        }
    }
    
    public Mob getMob(Char pl, int id) {
        short i;
        if (pl.zone != null && pl.zone.monsters != null) {
            for (i = 0; i < pl.zone.monsters.size(); i++) {
                if (pl.zone.monsters.get(i) != null && pl.zone.monsters.get(i).id == id) {
                    return pl.zone.monsters.get(i);
                }
            }
        }

        return null;
    }
    
    public void attack(Mob mob) {

    }
    
    public void attack(Char pl) {

        if (pl != null && pl.mobMe != null) {
            int dameHp = NinjaUtils.nextInt(this.damageOnMob2, this.damageOnMob);
            try {
                if (pl.mobAtk != -1 && pl.mobMe.template.id >= 211 && pl.mobMe.template.id <= 217) {
                    Mob mob = this.getMob(pl, pl.mobAtk);
                    if (mob != null && !mob.isDead) {
                        if (dameHp > 0) {
                            long now = System.currentTimeMillis();
                            if (now - pl.mobMe.lastTimeAttack > (pl.mobMe.attackDelay + 2000)) {
                                pl.mobMe.lastTimeAttack = now;
                                pl.zone.getService().mobMeAttack(pl, mob);

                                if (!mob.isDead && mob.hp > 0) {
                                    if (GiaTocAttackFirst == -1 && pl.clan != null){
                                        GiaTocAttackFirst = pl.clan.id;
                                    }
                                    mob.addHp(-dameHp);

                                    if (mob.hp < 0) {
                                        mob.hp = 0;
                                    }
                                    if (mob.hp == 0) {
                                        if (GiaTocAttackLast == -1 && pl.clan != null){
                                        GiaTocAttackLast = pl.clan.id;
                                    }
                                        mob.die();
                                        pl.mobAtk = -1;
                                    }
                                }
                                pl.zone.getService().attackMonster(dameHp, false, mob);
                            }
                        }
                    }
                }
            } catch (Exception var4) {
                Log.logException("Lỗi mob me attack  : ", Mob.class, var4);

            }
        }

    }
    public void roiItemLangCo(Char killer, Char master){
        if (this.zone.map.tilemap.isLangCo()) {
                        for (int i = 0; i < 5; i++) {
                            dropItem(killer, Mob.BOSS_LANG_CO_TTTS, master);
                        }
                        distributeClanPoints();
                    }
    }
    public void dead(Char killer, Char master) { // fix dame boss
        if (killer != null) {
            if (zone != null) {
                zone.mobDead(this, killer);
            }
            
            int dLevel = Math.abs(this.level - killer.level);
            if (Event.isKoroKing() && dLevel <= 10) {
                if (NinjaUtils.nextInt(2000) == -1) {
                    ((KoroKing) Event.getEvent()).bornKoroKing(this);
                }
                if (NinjaUtils.nextInt(2000) == 1) {
                    ((KoroKing) Event.getEvent()).infection(killer);
                }
            }
            if (killer.taskOrders != null) {
                for (TaskOrder task : killer.taskOrders) {
                    if (task.isComplete()) {
                        continue;
                    }
                    if (task.killId == this.template.id) {
                        if (task.taskId == TaskOrder.TASK_DAY) {
                            task.updateTask(1);
                        }
                        if (task.taskId == TaskOrder.TASK_BOSS) {
                            if (this.levelBoss == 3) {
                                task.updateTask(1);
                                //
                                Group group = killer.getGroup();
                                if (group != null) {
                                    List<Char> chars = group.getCharsInZone(killer.mapId, zone.id);
                                    for (Char _char : chars) {
                                        if (_char != null && _char != killer && !_char.isDead) {
                                            if (_char.taskOrders != null) {
                                                for (TaskOrder task2 : _char.taskOrders) {
                                                    if (task2.isComplete()) {
                                                        continue;
                                                    }
                                                    if (task2.killId == this.template.id) {
                                                        if (task2.taskId == TaskOrder.TASK_BOSS) {
                                                            task2.updateTask(1);
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                }
            }
            if (killer.taskMain != null) {
                if (killer.taskId != TaskName.NV_BAT_KHA_THI
                        || ((killer.taskMain.index == 1 && this.levelBoss == 1) || (killer.taskMain.index == 2 && this.levelBoss == 2))) {
                    killer.updateTaskKillMonster(this);
                    Group group = killer.getGroup();
                    if (group != null) {
                        List<Char> chars = group.getCharsInZone(killer.mapId, zone.id);
                        for (Char _char : chars) {
                            if (_char != null && _char != killer && !_char.isDead) {
                                if (_char.taskMain != null) {
                                    if (_char.taskMain.taskId == killer.taskMain.taskId && _char.taskMain.index == killer.taskMain.index) {
                                        _char.updateTaskKillMonster(this);
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (this.template.id == MobName.NGUOI_TUYET) {
                if (killer.clan != null) {
                    for (Char mem : killer.clan.getOnlineMembers()) {
                        mem.serverMessage(Char.setNameVip(killer.name) + " đã tiêu diệt người tuyết");
                        mem.getEventPoint().addPoint(Noel.TOP_KILL_SNOWMAN, 100);
                    }
                }
            } else if (this.template.id == MobName.HOP_BI_AN) {
                killer.addBossVuiXuan(this.x, this.y);
            } else if (this.template.id == MobName.QUAI_VAT) {
                killer.rewardVuiXuan();
            } else if (this.template.id == MobName.CHUOT_CANH_TY) {
                // killer.addEventPoint(1, Events.TOP_CHUOT);
            } else if (this.template.id == MobName.BOSS_TUAN_LOC) {
                killer.getEventPoint().addPoint(Noel.TOP_KILL_REINDEER_KING, 1);
                killer.addExp(8000000);
                if (killer.getSlotNull() == 0) {
                    return;
                }
                RandomCollection<Integer> rc = RandomItem.VUA_TUAN_LOC;
                int itemId = rc.next();
                Item itm = ItemFactory.getInstance().newItem(itemId);
                killer.addItemToBag(itm);
            } else if (this.template.id != MobName.BU_NHIN) {
                if (this.isBoss) {
                    
                    if (this.template.id == MobName.Juubi_Shinju) {
                        dropItem(killer, Mob.HANG_VI_THU, master);
                        this.isCantRespawn = true;
                        Karasumori.setStatusMob(this.template.id, 0);
                        Karasumori.sendMessage("Có 60 giây để nhặt vật phẩm.");
                        new Thread(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    Thread.sleep(60000L);
                                } catch (InterruptedException ex) {
                                    ex.printStackTrace();
                                }
                                Karasumori.isPickEggs = true;
                                Karasumori.setStatusMob(257, 5);
                                Karasumori.changeZone();
                            }
                        }).start();
                    }
                    if (this.template.id == MobName.KORO_KING) {
                        int itemIndex = killer.getIndexItemByIdInBag(ItemName.VIEN_THUOC_THAN_KY);
                        killer.removeItem(itemIndex, 1, true);
                        killer.addExp(5000000);
                        if (killer.getSlotNull() > 0) {
                            RandomCollection<Integer> rc = RandomItem.BUA_MAY_MAN;
                            int itemId = rc.next();
                            Item itm = ItemFactory.getInstance().newItem(itemId);
                            itm.initExpire();
                            killer.addItemToBag(itm);
                        }
                        return;
                    }
//                    if (zone.tilemap.id == 178) {
//                        for (int i = 0; i < 2; i++) {
//                            dropItem(killer, Mob.BOSS_LOANDAU, master);
//                        }
//                        distributeClanPoints();
//                    }
//                    
                    // fix dame boss
                    if (zone.tilemap.isNormal()) {
                        if (this.level == 45 || this.level == 65 || this.level == 55 || this.level == 75) {
                            for (int i = 0; i < 5; i++) {
                                dropItem(killer, Mob.VKBOSS, master);
                            }
                            distributeClanPoints();
                        }
                    }
                    //Đồ boss VDMQ
                    if (zone.tilemap.isVDMQ()) {
                        if (this.level == 90 || this.level == 100 || this.level == 110) {
                            for (int i = 0; i < 5; i++) {
                                dropItem(killer, Mob.VKBOSS, master);
                            }
                            for (int i = 0; i < 10; i++) {
                                dropItem(killer, Mob.BOSS_VDMQ, master);
                            }
                            distributeClanPoints();
                        }
                    }
                    
                    if (zone.tilemap.isNormal() && !zone.tilemap.isLangCo() /*&& !zone.tilemap.isLoanDau() */) { 
                        if (killer.mapId >= 162) {
                            for (int i = 0; i < 5; i++) {
                                dropItem(killer, Mob.BOSS, master);
                                
                            }
                        } else {
                            for (int i = 0; i < 5; i++) {
                                dropItem(killer, Mob.BOSS, master);
                            }
                        }
                        distributeClanPoints();
                    }
                    else if (zone.tilemap.id == 167) {
                        for (int i = 0; i < 10; i++) {
                            dropItem(killer, Mob.BOSS_LDGT, master);
                        }
                        distributeClanPoints();
                    }
//                    if (this.zone.map.tilemap.isLangCo()) {
//                        for (int i = 0; i < 5; i++) {
//                            dropItem(killer, Mob.BOSS_LANG_CO_TTTS, master);
//                        }
//                        distributeClanPoints();
//                    }
                    if (zone.tilemap.isDungeo9x()) {
                        for (int i = 0; i < 20; i++) {
                            dropItem(killer, Mob.YEN, master);
                        }
                    } else if (this.zone.map.tilemap.isDungeo()) {
                        int yen = NinjaUtils.nextInt(500000);
                        killer.addYen(yen);
                        killer.serverMessage("Bạn nhận được " + yen + " Yên");
                    }
                    if (Event.isVietnameseWomensDay() || Event.isInternationalWomensDay()) {
                        for (int i = 0; i < 20; i++) {
                            dropItem(killer, Mob.EVENT, master);
                        }
                    }

                    
                } else {
                    int idItem = killer.getIdItemTask(this.template.id);
                    if (idItem != -1 && (NinjaUtils.nextInt(3) == 0 || this.template.id == MobName.HEO_RUNG)) {
                        dropItem(killer, Mob.ITEM_TASK, master);
                    }
                    if (zone.tilemap.isLangCo()) {
                        if (NinjaUtils.nextInt(52) == 0) {
                            dropItem(killer, Mob.LANG_CO, master);
                        }
                    } else if (zone.tilemap.isLangTruyenThuyet()) {
                        if (NinjaUtils.nextInt(24) == 0) {
                            this.dropItem(killer, Mob.LANG_TRUYEN_THUYET, master);
                        }
//
                    } else if (zone.tilemap.isChienTruong()) {
                        if (NinjaUtils.nextInt(100) == 0) {
                            dropItem(killer, Mob.CHIEN_TRUONG, master);
                        }
                    } else if (zone.tilemap.isDungeoClan() && zone.isLastBossWasBorn && this.levelBoss == 1) {
                        dropItem(killer, Mob.CHIA_KHOA_CO_QUAN, master);
                    } else if (zone.tilemap.isDungeoClan() && this.template.id == 81) {
                        if (NinjaUtils.nextInt(10) == 5) {
                            dropItem(killer, Mob.LAM_THAO_DUOC, master);
                        }
                    } else if (zone.tilemap.isDungeoClan() && (this.template.id == MobName.BAO_QUAN || this.template.id == MobName.TU_HA_MA_THAN)) {
                        for (int i = 0; i < 10; i++) {
                            dropItem(killer, Mob.BOSS_LDGT, master);
                        }
                        distributeClanPoints();
                    } else if (dLevel <= 10) {
                        int[] percents = {5, 4, 1, 90};
                        byte[] types = {Mob.YEN, Mob.ITEM, Mob.EQUIP, -1};
                        int index = NinjaUtils.randomWithRate(percents, 100);
                        byte type = types[index];
                        if (type == -1) {
                            if (zone.tilemap.isVDMQ()) {
                                if (killer.isTNP && NinjaUtils.nextInt(250) < 5) {
                                    type = Mob.VDMQ;
                                }
                                if (killer.isKNP && NinjaUtils.nextInt(250) == 0) {
                                    type = Mob.VDMQ;
                                }
                            }
                            if (zone.tilemap.isDungeoClan()) {
                                if (NinjaUtils.nextInt(100) < 20) {
                                    type = Mob.LANH_DIA_GIA_TOC;
                                    
                                }
                                distributeClanPoints();
                            }
                        }
                        if (type != -1) {
                            dropItem(killer, type, master);
                        }
                    }
                    if (Event.isEvent()) {
                        int distance = 5;
                        int levelnlsk = 7; // fix level up nlsk
                        int percentage = 10;
                        if (killer.isTNP || killer.isKNP) {
                            distance = 10;
                        }
                        if (killer.isTNP) { /// up tnp ra thêm nlsk
                            percentage += 5;
                        } else if (killer.isKNP) {
                            percentage += 3;
                        }
                        if (zone.tilemap.isLangCo() || zone.tilemap.isVDMQ()) {
                            percentage += 2;
                        }
                        if (killer.user.activated != 1) { /// fix chưa kích hoạt giảm tỉ lệ up nlsk
                            percentage -= 5;
                        }
                        if (dLevel <= levelnlsk) {
                            int r = NinjaUtils.nextInt(100);
                            if (r < percentage) {
                                dropItem(killer, EVENT, master);
                            }
                        }

                        if (killer.isBiMa && Event.isHalloween()) {
                            if (dLevel <= 10) {
                                int r = NinjaUtils.nextInt(100);
                                if (r <= 5) {
                                    dropItem(killer, BI_MA, master);
                                }
                            }
                        }
//                        if (killer.isMayDo && Event.isCoHon()) {
//                            System.out.println("907-Mob");
//                            if (dLevel <= 10) {
//                                int r = NinjaUtils.nextInt(100);
//                                if (r <= 5) {
//                                    dropItem(killer,VDMQ, master);
//                                }
//                            }
//                        }
                    }
                    if ((this.levelBoss == 1 || this.levelBoss == 2) && template.id != MobName.HEO_RUNG && template.id != MobName.HEO_MOI) {
                        this.dropItem(killer, Mob.YEN, master);
                    }
                }
            }
            // isHuman
            if (killer.gloryTask != null) {
                if (Math.abs(killer.level - this.level) <= 10) {
                    if (this.levelBoss == 1) {
                        if (killer.gloryTask.type == GloryTask.TIEU_DIET_TINH_ANH) {
                            killer.gloryTask.updateProgress(1);
                        }
                    } else if (this.levelBoss == 2) {
                        if (killer.gloryTask.type == GloryTask.TIEU_DIET_THU_LINH) {
                            killer.gloryTask.updateProgress(1);
                        }
                    }
                }
            }
            if (killer.isModeRemove) {
                zone.waitingListDelete.add(this);
            } else {
                if (zone.tilemap.isDungeoClan()) {
                    if (this.template.id == MobName.LAM_THAO) {
                        zone.addMobForWatingListRespawn(this);
                    }
                } else if (!zone.tilemap.isDungeo()) {
                    if (!this.isBoss || this.template.id == MobName.HOP_BI_AN) {
                        zone.addMobForWatingListRespawn(this);
                    } else {
                        if (this.template.id == MobName.BOSS_TUAN_LOC || this.template.id == MobName.QUAI_VAT) {
                            killer.mob = null;
                        } else {
                            zone.waitingListDelete.add(this);
                        }
                    }
                }
                //fix hang9x
                else if (zone.tilemap.isDungeo() && (zone.tilemap.id == 157 || zone.tilemap.id == 158 || zone.tilemap.id == 159) && !this.isBoss) {
                    zone.addMobForWatingListRespawn(this);
                }
            }
            
        }
    }

    public void attack(Char p, int dameHp, int dameMp) {
        try {
            p.getService().npcAttackMe(this, dameHp, dameMp);
            zone.getService().npcAttackPlayer(this, p);
        } catch (Exception e) {
            Log.logException("mob attack er", Mob.class, e);
        }
    }

    public void addCharId(int charId) {
        if (!chars.contains(charId)) {
            chars.add(charId);
        }
    }

    public boolean checkExist(int charId) {
        for (int id : chars) {
            if (id == charId) {
                return true;
            }
        }
        return false;
    }

    public Vector<Char> getChars() {
        Vector<Char> chars = new Vector<>();
        Vector<Integer> clone = (Vector<Integer>) this.chars.clone();
        for (int id : clone) {
            Char _char = zone.findCharById(id);
            if (_char != null) {
                chars.addElement(_char);
            }
        }
        return chars;
    }

    public Char randomChar() {
        Char _char = null;
        Vector<Integer> chars = (Vector<Integer>) this.chars.clone();
        do {
            int size = chars.size();
            if (size == 0) {
                break;
            }
            int index = NinjaUtils.nextInt(size);
            int id = chars.get(index);
            Char tmp = zone.findCharById(id);
            if (tmp == null) {
                chars.remove(index);
            } else {
                if (!tmp.isCleaned && !tmp.isDead && !tmp.isInvisible()) {
                    int distance = NinjaUtils.getDistance(this.x, this.y, tmp.x, tmp.y);
                    if ((this.isBoss && distance > 600) || (!this.isBoss && distance > 300)) {
                        continue;
                    }
                    _char = tmp;
                    break;
                }
            }
        } while (_char == null);
        return _char;
    }

    public void update() {
        if (!this.isDead) {
            if (template.id == MobName.TRUNG_VI_THU && Karasumori.isPickEggs) {
                if (_char != null && timeWait > 0 && timeWait <= System.currentTimeMillis()) {
                    die();
                    zone.getService().attackMonster(maxHP, false, this);
                    Item im = ItemFactory.getInstance().newItem(ItemName.TRUNG_VI_THU);
                    _char.addItemToBag(im);
                    _char = null;
                    timeWait = 0;
                } else if (_char == null) {
                    _char = null;
                    timeWait = 0;
                }
            } else if (template.id != MobName.BACH_LONG_TRU && template.id != MobName.HAC_LONG_TRU) {
                if (template.id != MobName.BOSS_TUAN_LOC && template.id != MobName.NGUOI_TUYET
                        && template.id != MobName.HOP_BI_AN && template.id != MobName.QUAI_VAT) {
                    List<Char> list = zone.getChars();
                    if (list.size() > 0) {
                        int add = 0;
                        if (isBoss) {
                            add = 100;
                        }
                        for (Char _char : list) {
                            if (_char.isDead) {
                                continue;
                            }
                            if ((_char.faction == 0 && zone.tilemap.id == 99)
                                    || (_char.faction == 1 && zone.tilemap.id == 103) || _char.faction == 2) {
                                continue;
                            }
                            if (template.type == 4) {
                                int range = NinjaUtils.getDistance(this.x, this.y, _char.x, _char.y);
                                if (range < template.rangeMove + 50 + add) {
                                    if (!_char.isInvisible()) {
                                        addCharId(_char.id);
                                    }
                                }
                            } else {
                                if (this.y == _char.y && Math.abs(this.x - _char.x) < template.rangeMove + 20 + add) {
                                    if (!_char.isInvisible()) {
                                        addCharId(_char.id);
                                    }
                                }
                            }
                        }
                    }
                }
                if (!isIce && !isWind && !isDisable && template.id != MobName.BU_NHIN && template.id != MobName.MOC_NHAN
                        && template.id != MobName.THAO_DUOC && chars.size() > 0) {
                    long now = System.currentTimeMillis();
                    if (now - this.lastTimeAttack > this.attackDelay) {
                        this.lastTimeAttack = now;
                        attack();
                    }
                }
            }
            Effect eff5 = effects.get((byte) 5);
            if (eff5 != null) {
                callFireEffect(eff5);
            }
            Vector<Byte> removeEffect = new Vector<>();
            for (Entry<Byte, Effect> entry : this.effects.entrySet()) {
                Effect eff = entry.getValue();
                if (eff == null || eff.isExpired()) {
                    removeEffect.add(entry.getKey());
                }
            }
            if (this.template.id == 222) {
                zone.getService().addEffect(this, 210, 999, 999, 0);
                zone.getService().addEffect(this, 100, 999, 999, 0);
                zone.getService().addEffect(this, 97, 999, 999, 0);
            }
            for (byte b : removeEffect) {
                this.effects.remove(b);
                if (b == 1) {
                    zone.setFire(this, false);
                } else if (b == 2) {
                    zone.setIce(this, false);
                } else if (b == 3) {
                    zone.setWind(this, false);
                } else if (b == 14) {
                    zone.setMove(this, false);
                } else if (b == 0) {
                    zone.setDisable(this, false);
                }
            }
        }
    }

    public void callFireEffect(Effect eff5) { // hieu ung dot
        lock.lock();
        try {
            int charId = eff5.param2;
            int damage = eff5.param;

            zone.getService().callEffectNpc(this);
            int preHP = this.hp;
            Char p = zone.findCharById(charId);
            if (p == null) {
                return;
            }

            if (this.template.id == MobName.NGUOI_TUYET) {
                if (p.clan != null) {
                    damage = 1;
                } else {
                    damage = 0;
                }
            } else if (this.zone.tilemap.isDungeoClan() && this.hp - damage <= 0) {
                damage = 0;
            }

            if (this.template.id == MobName.BU_NHIN) {
                addHp(-(this.maxHP / 5));
            } else {
                addHp(-damage);
            }
            this.Fight(p, damage); // fix dame boss
            zone.getService().attackMonster(damage, false, this);
            int nextHP = this.hp;
            int hp = Math.abs(nextHP - preHP);
            p.addExp(this, hp);

            if (this.hp <= 0) {
                this.die();
            }
            if (this.isDead) {
                List<Char> masters = sortNinjaFight();
                Char master = masters.isEmpty() ? null : masters.get(0);
                Char killer = p.getOriginChar();
                this.dead(killer, master);  // fix dame boss
            }
            if (zone.tilemap.isDungeoClan()) {
                Territory.checkEveryAttack(p);
            }
        } finally {
            lock.unlock();
        }
    }

    public void addHp(int add) {
        this.hp += add;
    }
    
    public void ClearFight() {// fix dame boss
        this.nFight.clear();
                nFightGiaToc.clear();
    }

    public List<Char> sortNinjaFight() { 
        List<Map.Entry<Char, Integer>> entries = new ArrayList<>(this.nFight.entrySet());
        Collections.sort(entries, (e1, e2) -> Integer.compare(e2.getValue(), e1.getValue()));

        List<Char> topThree = new ArrayList<>();
        for (int i = 0; i < Math.min(3, entries.size()); i++) {
            Char charObj = ServerManager.findCharById(entries.get(i).getKey().id);
            if (charObj != null) {
                Char user = charObj.getOriginChar();
                if (user != null) {
                    topThree.add(user);
                }
            } 
        }
        return topThree; 
    }
     
    private boolean isRewardDistributed = false;
    private int GiaTocAttackFirst = -1;
    private int GiaTocAttackLast = -1;
    public List<Clan> sortGiaTocFight() { 
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(this.nFightGiaToc.entrySet());
        Collections.sort(entries, (e1, e2) -> Integer.compare(e2.getValue(), e1.getValue()));

        List<Clan> topClans = new ArrayList<>();
        for (int i = 0; i < Math.min(3, entries.size()); i++) {
            if (Clan.mapClan.get(entries.get(i).getKey()) != null){
           topClans.add(Clan.mapClan.get(entries.get(i).getKey()));
            }
        }
        return topClans; 
    }
    private int calcClanPoint(int giaTocId, int value){
        int valueReturn = value;
        if (giaTocId == GiaTocAttackFirst){
            valueReturn += 10;
        }
        if (giaTocId == GiaTocAttackLast){
            valueReturn += 10;

        }
        return valueReturn;
    }
    private String moreInfoClanPoint(int giaTocId){
        String sReturn = "[+"+calcClanPoint(giaTocId, 0) + "%]";
        
        return sReturn;
    }
    public void distributeClanPoints2() {
        if (isRewardDistributed) {
            return;
        }
        var totalUyDanh = 100 * this.level;
        List<Clan> topClans = sortGiaTocFight();

        if (!topClans.isEmpty() && topClans.get(0) != null && topClans.get(0) != null) {
            var percentGet = calcClanPoint(topClans.get(0).id, 55);
            var totalGet = totalUyDanh * percentGet / 100;
            topClans.get(0).addPrestige(totalGet);
            topClans.get(0).clanService.notification("Gia tộc đã nhận được " + totalGet + " điểm uy danh gia tộc " + moreInfoClanPoint(topClans.get(0).id));

        }
        if (topClans.size() >= 2 && topClans.get(1) != null && topClans.get(1) != null) {
            var percentGet = calcClanPoint(topClans.get(0).id, 35);
            var totalGet = totalUyDanh * percentGet / 100;
            topClans.get(1).addPrestige(totalGet);
            topClans.get(1).clanService.notification("Gia tộc đã nhận được " + totalGet + " điểm uy danh gia tộc " + moreInfoClanPoint(topClans.get(1).id));

        }
         if (topClans.size() >= 3 && topClans.get(2) != null && topClans.get(2) != null) {
            var percentGet = calcClanPoint(topClans.get(0).id, 20);
            var totalGet = totalUyDanh * percentGet / 100;
            topClans.get(2).addPrestige(totalGet);
            topClans.get(2).clanService.notification("Gia tộc đã nhận được " + totalGet + " điểm uy danh gia tộc " + moreInfoClanPoint(topClans.get(2).id));

        }
        isRewardDistributed = true;
    }
    public void distributeClanPoints() {
        if (isRewardDistributed) {
            return;
        }
        if (zone.map.tilemap.isLangCo() && isBoss){
            distributeClanPoints2();
            return;
        }
        var totalUyDanh = 100 * this.level;
        List<Char> topPlayers = sortNinjaFight();

        if (!topPlayers.isEmpty() && topPlayers.get(0) != null && topPlayers.get(0).clan != null) {
            var percentGet = 70;
            var totalGet = totalUyDanh * percentGet / 100;
            topPlayers.get(0).clan.addPrestige(totalGet);
            topPlayers.get(0).clan.clanService.notification(this.name + " Đã nhận được " + totalGet + " điểm uy danh gia tộc");

        }
        if (topPlayers.size() >= 2 && topPlayers.get(1) != null && topPlayers.get(1).clan != null) {
            var percentGet = 20;
            var totalGet = totalUyDanh * percentGet / 100;
            topPlayers.get(1).clan.addPrestige(totalGet);
                       topPlayers.get(1).clan.clanService.notification(this.name + " Đã nhận được " + totalGet + " điểm uy danh gia tộc");

        }
        if (topPlayers.size() >= 3 && topPlayers.get(2) != null && topPlayers.get(2).clan != null) {
            var percentGet = 10;
            var totalGet = totalUyDanh * percentGet / 100;
            topPlayers.get(2).clan.addPrestige(totalGet);
           topPlayers.get(2).clan.clanService.notification(this.name + " Đã nhận được " + totalGet + " điểm uy danh gia tộc");
        }

        List<Map.Entry<Char, Integer>> entries = new ArrayList<>(this.nFight.entrySet());
        entries.sort((e1, e2) -> Integer.compare(e2.getValue(), e1.getValue()));

        List<Char> remaining = new ArrayList<>();
        for (int i = 3; i < entries.size(); i++) {
            Char charObj = ServerManager.findCharById(entries.get(i).getKey().id);
            if (charObj != null) {
                Char user = charObj.getOriginChar();
                if (user != null && user.clan != null) {
                    remaining.add(user);
                }
            } else {
//                System.err.println("Error: Character with ID " + entries.get(i).getKey().id + " not found.");
            }
        }

        if (!remaining.isEmpty()) {
            int randomIndex = NinjaUtils.nextInt(remaining.size());
            Char randomBonusPlayer = remaining.get(randomIndex);
            if (randomBonusPlayer != null && randomBonusPlayer.clan != null) {
                var percentGet = 10;
            var totalGet = totalUyDanh * percentGet / 100;
                randomBonusPlayer.clan.addPrestige(totalGet);
                randomBonusPlayer.clan.clanService.notification(this.name + " Đã nhận được " + totalGet + " điểm uy danh gia tộc");
            }
        }
        isRewardDistributed = true;
    }

    public void Fight(Char p, int dame) { // fix dame boss
        this.nFight.merge(p,dame,Integer::sum);
        if (p.clan != null){
            this.nFightGiaToc.merge(p.clan.name, dame,Integer::sum);
        }

    }

}
