package com.nsoz.model;

import com.nsoz.constants.NpcName;
import com.nsoz.constants.CMDMenu;
import com.nsoz.util.NinjaUtils;
import com.nsoz.constants.ItemName;
import com.nsoz.constants.ItemOptionName;
import com.nsoz.item.Equip;
import com.nsoz.item.Item;
import com.nsoz.item.ItemManager;
import com.nsoz.item.ItemFactory;
import com.nsoz.item.ItemTemplate;
import com.nsoz.item.Mount;
import com.nsoz.map.item.ItemMap;
import com.nsoz.map.item.Envelope;
import com.nsoz.map.item.GiftBox;
import com.nsoz.map.item.ItemMapFactory;
import com.nsoz.option.ItemOption;
import java.text.DecimalFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.apache.commons.lang3.time.DateUtils;

public class NpcVip {

    private Char player;

    public void setPlayer(Char player) {
        this.player = player;
    }

    public void npcVIP() {
        String talk = (String) NinjaUtils.randomObject("Muốn Vip? Nạp lần đầu đi con!", "Muốn ngồi ở một vị trí không ai ngồi được thì phải chịu cảm giác không ai chịu được!");
        player.getService().npcChat(NpcName.VIP, talk);
        player.menus.add(new Menu(CMDMenu.EXECUTE, "Quà Mốc Nạp", () -> {
            player.menus.clear();
//menuc0
            if (this.player.rewardMOC <= 0) {
            player.menus.add(new Menu(CMDMenu.EXECUTE, "200K", () -> {
                if (player.user.tongnap >= 100000 && this.player.rewardMOC == 0) {
                    if (player.getSlotNull() < 3) {
                        player.warningBagFull();
                        return;
                    }
                    int yennhan = 0;
                    int luongnhan = 0;
                    int xunhan = 3000000;
                    DecimalFormat decimalFormat = new DecimalFormat("#,###");
                    player.addYen(yennhan);
                    player.addGold(luongnhan);
                    player.addCoin(xunhan);
                    StringBuilder notification = new StringBuilder("Bạn nhận được");
                    boolean hasRewards = false;

                    if (yennhan > 0) {
                        notification.append(" ").append(decimalFormat.format(yennhan)).append(" yên");
                        hasRewards = true;
                    }
                    if (luongnhan > 0) {
                        if (hasRewards) notification.append(","); 
                        notification.append(" ").append(decimalFormat.format(luongnhan)).append(" lượng");
                        hasRewards = true;
                    }
                    if (xunhan > 0) {
                        if (hasRewards) notification.append(","); 
                        notification.append(" ").append(decimalFormat.format(xunhan)).append(" xu");
                        hasRewards = true;
                    }

                    if (hasRewards) {
                        player.serverDialog(notification.toString());
                    }
                    for (int i = 0; i < 1; i++) {
                        Item bb = ItemFactory.getInstance().newItem(ItemName.BAT_BAO);
                        bb.isLock = true;
                        bb.setQuantity(1);
                        player.addItemToBag(bb);
                    }
                    this.player.rewardMOC += 1;
                } else {
                    player.serverDialog("Bạn chưa đạt mốc nạp hoặc đã nhận!!!");
                }
            }));
            }
//menuc1
            if (this.player.rewardMOC <= 1) {
            player.menus.add(new Menu(CMDMenu.EXECUTE, "500K", () -> {
                if (player.user.tongnap >= 200000 && this.player.rewardMOC == 1) {
                    if (player.getSlotNull() < 3) {
                        player.warningBagFull();
                        return;
                    }
                    int yennhan = 100000000;
                    int luongnhan = 0;
                    int xunhan = 5000000;
                    DecimalFormat decimalFormat = new DecimalFormat("#,###");
                    player.addYen(yennhan);
                    player.addGold(luongnhan);
                    player.addCoin(xunhan);
                    StringBuilder notification = new StringBuilder("Bạn nhận được");
                    boolean hasRewards = false;

                    if (yennhan > 0) {
                        notification.append(" ").append(decimalFormat.format(yennhan)).append(" yên");
                        hasRewards = true;
                    }
                    if (luongnhan > 0) {
                        if (hasRewards) notification.append(","); 
                        notification.append(" ").append(decimalFormat.format(luongnhan)).append(" lượng");
                        hasRewards = true;
                    }
                    if (xunhan > 0) {
                        if (hasRewards) notification.append(","); 
                        notification.append(" ").append(decimalFormat.format(xunhan)).append(" xu");
                        hasRewards = true;
                    }

                    if (hasRewards) {
                        player.serverDialog(notification.toString());
                    }
                    for (int i = 0; i < 2; i++) {
                        Item bb = ItemFactory.getInstance().newItem(ItemName.BAT_BAO);
                        bb.isLock = true;
                        bb.setQuantity(1);
                        player.addItemToBag(bb);
                    }
                    this.player.rewardMOC += 1;
                } else {
                    player.serverDialog("Bạn chưa đạt mốc nạp hoặc đã nhận!!!");
                }
            }));
            }
//menuc3
            if (this.player.rewardMOC <= 2) {
            player.menus.add(new Menu(CMDMenu.EXECUTE, "1M", () -> {
                if (player.user.tongnap >= 300000 && this.player.rewardMOC == 2) {
                    if (player.getSlotNull() < 3) {
                        player.warningBagFull();
                        return;
                    }
                    int yennhan = 200000000;
                    int luongnhan = 0;
                    int xunhan = 7000000;
                    DecimalFormat decimalFormat = new DecimalFormat("#,###");
                    player.addYen(yennhan);
                    player.addGold(luongnhan);
                    player.addCoin(xunhan);
                    StringBuilder notification = new StringBuilder("Bạn nhận được");
                    boolean hasRewards = false;

                    if (yennhan > 0) {
                        notification.append(" ").append(decimalFormat.format(yennhan)).append(" yên");
                        hasRewards = true;
                    }
                    if (luongnhan > 0) {
                        if (hasRewards) notification.append(","); 
                        notification.append(" ").append(decimalFormat.format(luongnhan)).append(" lượng");
                        hasRewards = true;
                    }
                    if (xunhan > 0) {
                        if (hasRewards) notification.append(","); 
                        notification.append(" ").append(decimalFormat.format(xunhan)).append(" xu");
                        hasRewards = true;
                    }

                    if (hasRewards) {
                        player.serverDialog(notification.toString());
                    }
                    for (int i = 0; i < 4; i++) {
                        Item rbn = ItemFactory.getInstance().newItem(ItemName.BAT_BAO);
                        rbn.isLock = true;
                        rbn.setQuantity(1);
                        player.addItemToBag(rbn);
                    }

                    for (int i = 0; i < 1; i++) {
                        Item x4 = ItemFactory.getInstance().newItem(ItemName.PET_YEU_TINH);
                        x4.options.add(new ItemOption(125, 5000));
                        x4.options.add(new ItemOption(87, 5000));
                        x4.upgrade = 16;
                        x4.isLock = true;
                        x4.setQuantity(1);
                        player.addItemToBag(x4);
                    }
                    for (int i = 0; i < 1; i++) {
                        Item x4 = ItemFactory.getInstance().newItem(ItemName.PET_BONG_MA);
                        x4.options.add(new ItemOption(125, 5000));
                        x4.options.add(new ItemOption(87, 5000));
                        x4.upgrade = 16;
                        x4.isLock = true;
                        x4.setQuantity(1);
                        player.addItemToBag(x4);
                    }                    this.player.rewardMOC += 1;
                } else {
                    player.serverDialog("Bạn chưa đạt mốc nạp hoặc đã nhận!!!");
                }
            }));
            }
//menuc4
            if (this.player.rewardMOC <= 3) {
            player.menus.add(new Menu(CMDMenu.EXECUTE, "2M", () -> {
                if (player.user.tongnap >= 500000 && this.player.rewardMOC == 3) {
                    if (player.getSlotNull() < 4) {
                        player.warningBagFull();
                        return;
                    }
                    int yennhan = 300000000;
                    int luongnhan = 0;
                    int xunhan = 10000000;
                    DecimalFormat decimalFormat = new DecimalFormat("#,###");
                    player.addYen(yennhan);
                    player.addGold(luongnhan);
                    player.addCoin(xunhan);
                    StringBuilder notification = new StringBuilder("Bạn nhận được");
                    boolean hasRewards = false;

                    if (yennhan > 0) {
                        notification.append(" ").append(decimalFormat.format(yennhan)).append(" yên");
                        hasRewards = true;
                    }
                    if (luongnhan > 0) {
                        if (hasRewards) notification.append(","); 
                        notification.append(" ").append(decimalFormat.format(luongnhan)).append(" lượng");
                        hasRewards = true;
                    }
                    if (xunhan > 0) {
                        if (hasRewards) notification.append(","); 
                        notification.append(" ").append(decimalFormat.format(xunhan)).append(" xu");
                        hasRewards = true;
                    }

                    if (hasRewards) {
                        player.serverDialog(notification.toString());
                    }
                    for (int i = 0; i < 2; i++) {
                        Item rbn = ItemFactory.getInstance().newItem(ItemName.RUONG_BACH_NGAN);
                        rbn.isLock = true;
                        rbn.setQuantity(1);
                        player.addItemToBag(rbn);
                    }
                    if (player.gender == 1) {
                        Item aoNguThan = ItemFactory.getInstance().newItem(ItemName.AO_NGU_THAN);
                        aoNguThan.isLock = true;
                        aoNguThan.options.add(new ItemOption(125, 7000));
                        aoNguThan.options.add(new ItemOption(87, 7000));
                        aoNguThan.upgrade = 16;
                        aoNguThan.setQuantity(1);
                        player.addItemToBag(aoNguThan);
                    } else if (player.gender == 0) {
                        Item aoTanThoi = ItemFactory.getInstance().newItem(ItemName.AO_TAN_THOI);
                        aoTanThoi.isLock = true;
                        aoTanThoi.options.add(new ItemOption(125, 7000));
                        aoTanThoi.options.add(new ItemOption(87, 7000));
                        aoTanThoi.upgrade = 16;
                        aoTanThoi.setQuantity(1);
                        player.addItemToBag(aoTanThoi);
                    }

                    this.player.rewardMOC += 1;
                } else {
                    player.serverDialog("Bạn chưa đạt mốc nạp hoặc đã nhận!!!");
                }
            }));
            }
//menuc5
            if (this.player.rewardMOC <= 4) {
            player.menus.add(new Menu(CMDMenu.EXECUTE, "5M", () -> {
                if (player.user.tongnap >= 1000000 && this.player.rewardMOC == 4) {
                    if (player.getSlotNull() < 7) {
                        player.warningBagFull();
                        return;
                    }
                    int yennhan = 500000000;
                    int luongnhan = 0;
                    int xunhan = 20000000;
                    DecimalFormat decimalFormat = new DecimalFormat("#,###");
                    player.addYen(yennhan);
                    player.addGold(luongnhan);
                    player.addCoin(xunhan);
                    StringBuilder notification = new StringBuilder("Bạn nhận được");
                    boolean hasRewards = false;

                    if (yennhan > 0) {
                        notification.append(" ").append(decimalFormat.format(yennhan)).append(" yên");
                        hasRewards = true;
                    }
                    if (luongnhan > 0) {
                        if (hasRewards) notification.append(","); 
                        notification.append(" ").append(decimalFormat.format(luongnhan)).append(" lượng");
                        hasRewards = true;
                    }
                    if (xunhan > 0) {
                        if (hasRewards) notification.append(","); 
                        notification.append(" ").append(decimalFormat.format(xunhan)).append(" xu");
                        hasRewards = true;
                    }

                    if (hasRewards) {
                        player.serverDialog(notification.toString());
                    }
                    for (int i = 0; i < 5; i++) {
                        Item rbn = ItemFactory.getInstance().newItem(ItemName.RUONG_BACH_NGAN);
                        rbn.isLock = true;
                        rbn.setQuantity(1);
                        player.addItemToBag(rbn);
                    }

                    for (int i = 0; i < 1; i++) {
                        Item x4 = ItemFactory.getInstance().newItem(ItemName.MAT_NA_INU);
                        x4.isLock = true;
                        x4.options.add(new ItemOption(125, 13000));
                        x4.options.add(new ItemOption(87, 13000));
                        x4.upgrade = 16;
                        x4.isLock = true;
                        x4.setQuantity(1);
                        player.addItemToBag(x4);
                    }

                    this.player.rewardMOC += 1;
                } else {
                    player.serverDialog("Bạn chưa đạt mốc nạp hoặc đã nhận!!!");
                }
            }));
            }

//menuc6
            if (this.player.rewardMOC <= 5) {
            player.menus.add(new Menu(CMDMenu.EXECUTE, "10M", () -> {
                if (player.user.tongnap >= 1500000 && this.player.rewardMOC == 5) {
                    if (player.getSlotNull() < 5) {
                        player.warningBagFull();
                        return;
                    }
                    int yennhan = 1000000000;
                    int luongnhan = 0;
                    int xunhan = 50000000;
                    DecimalFormat decimalFormat = new DecimalFormat("#,###");
                    player.addYen(yennhan);
                    player.addGold(luongnhan);
                    player.addCoin(xunhan);
                    StringBuilder notification = new StringBuilder("Bạn nhận được");
                    boolean hasRewards = false;

                    if (yennhan > 0) {
                        notification.append(" ").append(decimalFormat.format(yennhan)).append(" yên");
                        hasRewards = true;
                    }
                    if (luongnhan > 0) {
                        if (hasRewards) notification.append(","); 
                        notification.append(" ").append(decimalFormat.format(luongnhan)).append(" lượng");
                        hasRewards = true;
                    }
                    if (xunhan > 0) {
                        if (hasRewards) notification.append(","); 
                        notification.append(" ").append(decimalFormat.format(xunhan)).append(" xu");
                        hasRewards = true;
                    }

                    if (hasRewards) {
                        player.serverDialog(notification.toString());
                    }
                    for (int i = 0; i < 10; i++) {
                        Item rbn = ItemFactory.getInstance().newItem(ItemName.RUONG_HUYEN_BI);
                        rbn.isLock = true;
                        rbn.setQuantity(1);
                        player.addItemToBag(rbn);
                    }
                    
                    if (player.gender == 1) {
                        Item aoNguThan = ItemFactory.getInstance().newItem(ItemName.NHAT_TU_LAM_PHONG);
                        aoNguThan.isLock = true;
                        aoNguThan.options.add(new ItemOption(125, 17000));
                        aoNguThan.options.add(new ItemOption(87, 17000));
                        aoNguThan.upgrade = 16;
                        aoNguThan.setQuantity(1);
                        player.addItemToBag(aoNguThan);
                    } else if (player.gender == 0) {
                        Item aoTanThoi = ItemFactory.getInstance().newItem(ItemName.THIEN_NGUYET_CHI_NU);
                        aoTanThoi.isLock = true;
                        aoTanThoi.options.add(new ItemOption(125, 17000));
                        aoTanThoi.options.add(new ItemOption(87, 17000));
                        aoTanThoi.upgrade = 16;
                        aoTanThoi.setQuantity(1);
                        player.addItemToBag(aoTanThoi);
                    }
                    
                    this.player.rewardMOC += 1;
                } else {
                    player.serverDialog("Bạn chưa đạt mốc nạp hoặc đã nhận!!!");
                }
            }));
            }
//menuc7
            if (this.player.rewardMOC <= 6) {
            player.menus.add(new Menu(CMDMenu.EXECUTE, "15M", () -> {
                if (player.user.tongnap >= 2000000 && this.player.rewardMOC == 6) {
                    if (player.getSlotNull() < 5) {
                        player.warningBagFull();
                        return;
                    }
                    int yennhan = 1000000000;
                    int luongnhan = 0;
                    int xunhan = 100000000;
                    DecimalFormat decimalFormat = new DecimalFormat("#,###");
                    player.addYen(yennhan);
                    player.addGold(luongnhan);
                    player.addCoin(xunhan);
                    StringBuilder notification = new StringBuilder("Bạn nhận được");
                    boolean hasRewards = false;

                    if (yennhan > 0) {
                        notification.append(" ").append(decimalFormat.format(yennhan)).append(" yên");
                        hasRewards = true;
                    }
                    if (luongnhan > 0) {
                        if (hasRewards) notification.append(","); 
                        notification.append(" ").append(decimalFormat.format(luongnhan)).append(" lượng");
                        hasRewards = true;
                    }
                    if (xunhan > 0) {
                        if (hasRewards) notification.append(","); 
                        notification.append(" ").append(decimalFormat.format(xunhan)).append(" xu");
                        hasRewards = true;
                    }

                    if (hasRewards) {
                        player.serverDialog(notification.toString());
                    }
                    for (int i = 0; i < 15; i++) {
                        Item rbn = ItemFactory.getInstance().newItem(ItemName.RUONG_HUYEN_BI);
                        rbn.isLock = true;
                        rbn.setQuantity(1);
                        player.addItemToBag(rbn);
                    }

//                    for (int i = 0; i < 1; i++) {
//                        Item x4 = ItemFactory.getInstance().newItem(ItemName.NHAT_TU_LAM_PHONG);
//                        x4.isLock = false;
//                        x4.options.add(new ItemOption(125, 17000));
//                        x4.options.add(new ItemOption(87, 17000));
//                        x4.upgrade = 16;
//                        x4.isLock = false;
//                        x4.setQuantity(1);
//                        player.addItemToBag(x4);
//                    }

                    this.player.rewardMOC += 1;
                } else {
                    player.serverDialog("Bạn chưa đạt mốc nạp hoặc đã nhận!!!");
                }
            }));
            }
//menuc8
//            player.menus.add(new Menu(CMDMenu.EXECUTE, "5M", () -> {
//                if (player.user.tongnap >= 5000000 && this.player.rewardMOC == 7) {
//                    if (player.getSlotNull() < 10) {
//                        player.warningBagFull();
//                        return;
//                    }
//                    int yennhan = 1000000000;
//                    int luongnhan = 0;
//                    int xunhan = 200000000;
//                    DecimalFormat decimalFormat = new DecimalFormat("#,###");
//                    player.addYen(yennhan);
//                    player.addGold(luongnhan);
//                    player.addCoin(xunhan);
//                    player.serverDialog("Bạn nhận được " + decimalFormat.format(yennhan)
//                            + " yên, " + decimalFormat.format(luongnhan)
//                            + " lượng và " + decimalFormat.format(xunhan) + " xu");
//
//                    for (int i = 0; i < 1; i++) {
//                        Item rhb = ItemFactory.getInstance().newItem(ItemName.RUONG_HUYEN_BI);
//                        rhb.isLock = false;
//                        rhb.setQuantity(1);
//                        player.addItemToBag(rhb);
//                    }
//
//                    for (int i = 0; i < 1; i++) {
//                        Item w = ItemFactory.getInstance().newItem(ItemName.PHA_LE); // cai trang
//                        w.isLock = false;
//                        w.setQuantity(5000);
//                        player.addItemToBag(w);
//                    }
//
//                    for (int i = 0; i < 1; i++) {
//                        Item tvt = ItemFactory.getInstance().newItem(1174); // danh hiệu tỷ phú
//                        tvt.isLock = false;
//                        tvt.setQuantity(1);
//                        player.addItemToBag(tvt);
//                    }
//                    for (int i = 0; i < 5; i++) {
//                        Item x4 = ItemFactory.getInstance().newItem(ItemName.LINH_CHI_VAN_NAM);
//                        x4.isLock = false;
//                        x4.setQuantity(1);
//                        player.addItemToBag(x4);
//                    }
//                    for (int i = 0; i < 1; i++) {
//                        Item x5 = ItemFactory.getInstance().newItem(1240);
//                        x5.isLock = false;
//                        x5.setQuantity(1);
//                        player.addItemToBag(x5);
//                    }
//
//                    this.player.rewardMOC += 1;
//                } else {
//                    player.serverDialog("Bạn chưa đạt mốc nạp hoặc đã nhận!!!");
//                }
//            }));
//menuc9
//            player.menus.add(new Menu(CMDMenu.EXECUTE, "8M", () -> {
//                if (player.user.tongnap >= 8000000 && this.player.rewardMOC == 8) {
//                    if (player.getSlotNull() < 10) {
//                        player.warningBagFull();
//                        return;
//                    }
//                    int yennhan = 1000000000;
//                    int luongnhan = 0;
//                    int xunhan = 300000000;
//                    DecimalFormat decimalFormat = new DecimalFormat("#,###");
//                    player.addYen(yennhan);
//                    player.addGold(luongnhan);
//                    player.addCoin(xunhan);
//                    player.serverDialog("Bạn nhận được " + decimalFormat.format(yennhan)
//                            + " yên, " + decimalFormat.format(luongnhan)
//                            + " lượng và " + decimalFormat.format(xunhan) + " xu");
//
//                    for (int i = 0; i < 1; i++) {
//                        Item rhb = ItemFactory.getInstance().newItem(ItemName.RUONG_HUYEN_BI);
//                        rhb.isLock = false;
//                        rhb.setQuantity(1);
//                        player.addItemToBag(rhb);
//                    }
//
//                    for (int i = 0; i < 1; i++) {
//                        Item w = ItemFactory.getInstance().newItem(ItemName.SUKAIGAN); // mat 10
//                        w.isLock = false;
//                        w.setQuantity(1);
//                        player.addItemToBag(w);
//                    }
//
//                    for (int i = 0; i < 1; i++) {
//                        Item tvt = ItemFactory.getInstance().newItem(594); // mat na thanh giong
//                        tvt.isLock = false;
//                        tvt.setQuantity(1);
//                        player.addItemToBag(tvt);
//                    }
//                    for (int i = 0; i < 5; i++) {
//                        Item x4 = ItemFactory.getInstance().newItem(ItemName.LINH_CHI_VAN_NAM);
//                        x4.isLock = false;
//                        x4.setQuantity(1);
//                        player.addItemToBag(x4);
//                    }
//                    for (int i = 0; i < 1; i++) {
//                        Item x5 = ItemFactory.getInstance().newItem(ItemName.TUI_QUA_NOEL); // ngoc 
//                        x5.isLock = false;
//                        x5.setQuantity(1000);
//                        player.addItemToBag(x5);
//                    }
//
//                    this.player.rewardMOC += 1;
//                } else {
//                    player.serverDialog("Bạn chưa đạt mốc nạp hoặc đã nhận!!!");
//                }
//            }));
            player.menus.add(new Menu(CMDMenu.EXECUTE, "Xem Mốc Nạp", () -> {
                DecimalFormat decimalFormat = new DecimalFormat("#,###");
                player.getService().showAlert("MỐC NẠP",
                        "Mốc nạp hiện tại của bạn là " + decimalFormat.format(player.user.tongnap) + " Cành");
            }));
            player.getService().openUIMenu();
        }));

        player.menus.add(new Menu(CMDMenu.EXECUTE, "Quà Nạp", () -> {
            String text = "Mốc Nạp 200k\n"
                    + "+ Bát Bảo x1\n"
                    + "+ 3M xu \n"
                    + "\n"
                    + "Mốc Nạp 500k\n"
                    + "+ Bát Bảo x2\n"
                    + "+ 100M Yên\n"
                    + "+ 5m xu\n"
                    + "\n"
                    + "Mốc Nạp 1M\n"
                    + "+ Bát Bảo x4\n"
                    + "+ 7M xu\n"
                    + "+ 200M Yên\n"
                    + "+ Pet Yêu Tinh +16\n"
                    + "+ Pet Bóng Ma +16\n"
                    + "\n"
                    + "Mốc Nạp 2M\n"
                    + "+ Rương Bạch Ngân x2\n"
                    + "+ 300M yên \n"
                    + "+ 10M xu\n"
                    + "+ Áo Dài +16\n"
                    + "\n"
                    + "Mốc Nạp 5M\n"
                    + "+ Rương Bach Ngân x5\n"
                    + "+ 500M Yên\n"
                    + "+ 20M xu\n"
                    + "+ Mặt Nạ Inu +16\n"
                    + "\n"
                    + "Mốc Nạp 10M\n"
                    + "+ Rương Huyền Bí x10\n"
                    + "+ Linh Chi Vạn Năm 3 cái\n"
                    + "+ 50M xu\n"
                    + "+ 1B Yên\n"
                    + "+ Nhật Tử Lam Phong Hoặc Thiên Nguyệt Chi Nữ\n"
                    + "\n"
                    + "Mốc Nạp 15M\n"
                    + "+ Rương Huyền Bí x15\n"
                    + "+ 100M xu\n"
                    + "+ 1B Yên\n"
                    //                    + "\n"
                    //                    + "Mốc Nạp 5m\n"
                    //                    + "+ Rương Huyền Bí\n"
                    //                    + "+ Linh Chi Vạn Năm 5 cái\n"
                    //                    + "+ 5000 Mảnh Pha Lê\n"
                    //                    + "+ Danh Hiệu Tỷ Phú\n"
                    //                    + "+ 200m xu\n"
                    //                    + "+ 1 tỷ Yên\n"
                    //                    + "+ Búa Blackpink\n"
                    //                    + "\n"
                    //                    + "Mốc Nạp 8m\n"
                    //                    + "+ Rương Huyền Bí\n"
                    //                    + "+ Linh Chi Vạn Năm 5 cái\n"
                    //                    + "+ Mắt 10\n"
                    //                    + "+ MN Thánh Gióng(có thể đổi mn khác)\n"
                    //                    + "+ 300m xu\n"
                    //                    + "+ 1 tỷ Yên\n"
                    //                    + "+ 1000 Túi Ngọc(Ngọc 1)\n"
                    + "";
            player.getService().showAlert("Quà Nạp", text);
        }));
    }
}
