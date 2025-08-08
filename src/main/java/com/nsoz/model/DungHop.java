package com.nsoz.model;

import com.nsoz.constants.CMDConfirmPopup;
import com.nsoz.constants.CMDMenu;
import com.nsoz.item.Item;
import com.nsoz.item.ItemFactory;
import com.nsoz.item.ItemTemplate;
import com.nsoz.option.ItemOption;
import com.nsoz.store.ItemStore;
import com.nsoz.store.Store;
import com.nsoz.store.StoreManager;
import com.nsoz.util.NinjaUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 *
 * @author Administrator
 */
public class DungHop {

    public static int[] percent_up = new int[]{50, 35, 20, 10};
    public static int[] gold_up = new int[]{100, 200, 400, 800};
    public static int[] coin_up = new int[]{200000, 400000, 800000, 1600000};
    public static int[] percent_keep = new int[]{25, 50, 75, 100};
    public static int[] num_card_up = new int[]{5, 7, 9, 11, 13, 15};

    public static void doDungHop(Char _char, int gender, int itemTypeTemplate, int sys, int classId) {
        if (_char.isClone()) {
            _char.warningClone();
        } else if (_char.level < 60) {
            _char.getService().serverMessage("Trình độ phải từ 60 trở lên");
        } else if (_char.getSlotNull() == 0) {
            _char.warningBagFull();
        } else {
            int numCard = getNumCard(itemTypeTemplate);
            boolean isContinute = true;
            short itemId;
            for (itemId = 1086; itemId <= 1091; itemId++) {
                if (_char.getQuantityItemById(itemId) < numCard) {
                    isContinute = false;
                    break;
                }
            }
            if (!isContinute) {
                _char.getService().serverMessage("Không đủ thẻ dung hợp!");
            } else {
                HashMap<Integer, Byte> storeTypes = new HashMap<>();
                storeTypes.put(1, StoreManager.TYPE_WEAPON);
                storeTypes.put(3, StoreManager.TYPE_NECKLACE);
                storeTypes.put(5, StoreManager.TYPE_RING);
                storeTypes.put(7, StoreManager.TYPE_PEARL);
                storeTypes.put(9, StoreManager.TYPE_SPELL);
                if (gender == 1) {
                    storeTypes.put(0, StoreManager.TYPE_MEN_HAT);
                    storeTypes.put(2, StoreManager.TYPE_MEN_SHIRT);
                    storeTypes.put(4, StoreManager.TYPE_MEN_GLOVES);
                    storeTypes.put(6, StoreManager.TYPE_MEN_PANT);
                    storeTypes.put(8, StoreManager.TYPE_MEN_SHOES);
                } else {
                    storeTypes.put(0, StoreManager.TYPE_WOMEN_HAT);
                    storeTypes.put(2, StoreManager.TYPE_WOMEN_SHIRT);
                    storeTypes.put(4, StoreManager.TYPE_WOMEN_GLOVES);
                    storeTypes.put(6, StoreManager.TYPE_WOMEN_PANT);
                    storeTypes.put(8, StoreManager.TYPE_WOMEN_SHOES);
                }
                byte type = storeTypes.get(itemTypeTemplate);
                Store store = StoreManager.getInstance().find(type);
                ItemStore itemStore = store.stream().filter((t) -> {
                    ItemTemplate template = t.getTemplate();
                    if (store.getType() == StoreManager.TYPE_WEAPON) {
                        if ((classId == 1 && !template.isKiem()) || (classId == 2 && !template.isTieu())
                                || (classId == 3 && !template.isKunai()) || (classId == 4 && !template.isCung())
                                || (classId == 5 && !template.isDao()) || (classId == 6 && !template.isQuat())) {
                            return false;
                        }
                    }
                    return itemTypeTemplate == template.type && template.level / 10 == 6;
                }).findFirst().orElse(null);
                if (itemStore != null) {
                    Item add = ItemFactory.getInstance().newItem(itemStore.getItemID());
                    add.sys = itemStore.getSys();
                    int giatritang = getGiatritang(0);
                    add.options.add(new ItemOption(155, 10));
                    add.options.add(new ItemOption(177, giatritang));
                    List<ItemOption> minOptions = itemStore.getMinOptions();
                    List<ItemOption> options = itemStore.getMaxOptions();
                    for (int i = 0; i < options.size(); i++) {
                        ItemOption minOption = minOptions.get(i);
                        ItemOption o = options.get(i);
                        int templateId = o.optionTemplate.id;
                        int param = NinjaUtils.nextInt(minOption.param, o.param);
                        param += param / 100 * giatritang;
                        if (o.optionTemplate.type == 7) {
                            param = o.param;
                        }
                        if (NinjaUtils.nextInt(100) < 50 || o.optionTemplate.type == 7) {
                            add.options.add(new ItemOption(templateId, param));
                        }
                    }
                    add.isLock = false;
                    _char.addItemToBag(add);
                    for (int i = 1086; i <= 1091; i++) {
                        _char.removeItem(_char.getIndexItemByIdInBag(i), numCard, true);
                    }
                }
            }
        }
    }

    public static void doUpgrade(Char player, Item item) {
        if (item != null) {
            player.itemSelect[player.typeDungHop] = item;
            if (((player.typeDungHop == 1 && (item.template.id == 242 || item.template.id == 284 || item.template.id == 285 || item.template.id == 475)) || (item.template.isTypeBody() && item.template.type < 10 && item.upgrade < 1 && !item.hasOption(85) && ((player.typeDungHop == 0 && item.getParamById(155) > 0) || (player.typeDungHop == 2 && (!item.template.isTypeWeapon() || ((item.template.isKiem() && player.itemSelect[0].template.isKiem()) || (item.template.isTieu() && player.itemSelect[0].template.isTieu()) || (item.template.isKunai() && player.itemSelect[0].template.isKunai()) || (item.template.isCung() && player.itemSelect[0].template.isCung()) || (item.template.isDao() && player.itemSelect[0].template.isDao()) || (item.template.isQuat() && player.itemSelect[0].template.isQuat()))) && player.itemSelect[0].template.level + 10 == item.template.level))))) {
                switch (player.typeDungHop) {
                    case 0 -> {
                        if (item.template.level > 99) {
                            player.getService().serverMessage("Vật phẩm đã đạt cấp tối đa.");
                        } else {
                            player.menus.clear();
                            player.menus.add(new Menu(CMDMenu.EXECUTE, "Không dùng bảo hiểm", () -> {
                                player.typeDungHop = 2;
                                player.setCommandBox(Char.NANG_DUNG_HOP);
                                player.getService().openUIDungHop();
                            }));
                            player.menus.add(new Menu(CMDMenu.EXECUTE, "Dùng bảo hiểm", () -> {
                                player.typeDungHop = 1;
                                player.setCommandBox(Char.NANG_DUNG_HOP);
                                player.getService().openUIDungHop();
                            }));
                            player.getService().openUIMenu();
                        }
                    }
                    case 1 -> {
                        player.typeDungHop = 2;
                        player.setCommandBox(Char.NANG_DUNG_HOP);
                        player.getService().openUIDungHop();
                    }
                    case 2 -> {
                        player.menus.clear();
                        player.menus.add(new Menu(CMDMenu.EXECUTE, "Nâng cấp thường", () -> {
                            player.setConfirmPopup(new ConfirmPopup(CMDConfirmPopup.NANG_DUNG_HOP_NORMAL, "Nâng cấp " + player.itemSelect[0].template.name + "\n"
                                    + "Tỉ lệ nâng: " + percent_up[getIndexItem(player.itemSelect[0])] + "%" + (player.itemSelect[1] != null ? (". Bảo hiểm: " + percent_keep[getIndexProtect(player.itemSelect[1])] + "%") : "") + "\n"
                                    + "Tiêu hao " + coin_up[getIndexItem(player.itemSelect[0])] + " xu"
                                    + (player.itemSelect[1] != null ? ", 1 " + player.itemSelect[1].template.name + ", " + getNumCard_2(player.itemSelect[0]) + " thẻ dung hợp các loại" : ", " + getNumCard_2(player.itemSelect[0]) + " thẻ dung hợp các loại") + "\n"
                                    + "Nâng cấp thường"));
                            player.getService().openUIConfirmID();
                        }));
                        player.menus.add(new Menu(CMDMenu.EXECUTE, "Nâng cấp cẩn thận", () -> {
                            player.setConfirmPopup(new ConfirmPopup(CMDConfirmPopup.NANG_DUNG_HOP_VIP, "Nâng cấp " + player.itemSelect[0].template.name + "\n"
                                    + "Tỉ lệ nâng: " + percent_up[getIndexItem(player.itemSelect[0])] + "%" + (player.itemSelect[1] != null ? (". Bảo hiểm: " + percent_keep[getIndexProtect(player.itemSelect[1])] + "%") : "") + "\n"
                                    + "Tiêu hao " + coin_up[getIndexItem(player.itemSelect[0])] + " xu, "  + (gold_up[getIndexItem(player.itemSelect[0])] * 2) + " lượng"
                                    + (player.itemSelect[1] != null ? ", 1 " + player.itemSelect[1].template.name + ", " + getNumCard_2(player.itemSelect[0]) + " thẻ dung hợp các loại" : ", " + getNumCard_2(player.itemSelect[0]) + " thẻ dung hợp các loại") + "\n"
                                    + "Nâng cấp cẩn thận"));
                            player.getService().openUIConfirmID();
                        }));
                        player.getService().openUIMenu();
                    }
                    default -> {
                    }
                }
            } else {
                player.getService().serverMessage("Vật phẩm không hợp lệ");
            }
        }
    }

    public static void confirm(Char c, boolean isVip) {
        c.setCommandBox(Char.RUONG_DO);
        c.getService().sendDataBox();
        try {
            Item main = c.itemSelect[0];
            Item pro = c.itemSelect[1];
            Item im = c.itemSelect[2];
            if (main != null && im != null) {
                int numCard = getNumCard_2(main);
                boolean isContinute = true;
                short itemId;
                for (itemId = 1086; itemId <= 1091; itemId++) {
                    if (c.getQuantityItemById(itemId) < numCard) {
                        isContinute = false;
                        break;
                    }
                }
                if (!isContinute) {
                    c.getService().serverMessage("Không đủ thẻ dung hợp");
                } else {
                    int perup = percent_up[getIndexItem(main)];
                    for (int i = 1086; i <= 1091; i++) {
                        c.removeItem(c.getIndexItemByIdInBag(i), numCard, true);
                    }
                    if (pro != null) {
                        c.removeItem(pro.index, pro.getQuantity(), true);
                    }
                    if (isVip) {
                        c.addGold(-gold_up[getIndexItem(main)]);
                    }
                    c.addCoin(-coin_up[getIndexItem(main)]);
                    if (NinjaUtils.nextInt(100) < perup) {
                        HashMap<Integer, Byte> storeTypes = new HashMap<>();
                        storeTypes.put(1, StoreManager.TYPE_WEAPON);
                        storeTypes.put(3, StoreManager.TYPE_NECKLACE);
                        storeTypes.put(5, StoreManager.TYPE_RING);
                        storeTypes.put(7, StoreManager.TYPE_PEARL);
                        storeTypes.put(9, StoreManager.TYPE_SPELL);
                        if (main.template.gender == 1) {
                            storeTypes.put(0, StoreManager.TYPE_MEN_HAT);
                            storeTypes.put(2, StoreManager.TYPE_MEN_SHIRT);
                            storeTypes.put(4, StoreManager.TYPE_MEN_GLOVES);
                            storeTypes.put(6, StoreManager.TYPE_MEN_PANT);
                            storeTypes.put(8, StoreManager.TYPE_MEN_SHOES);
                        } else {
                            storeTypes.put(0, StoreManager.TYPE_WOMEN_HAT);
                            storeTypes.put(2, StoreManager.TYPE_WOMEN_SHIRT);
                            storeTypes.put(4, StoreManager.TYPE_WOMEN_GLOVES);
                            storeTypes.put(6, StoreManager.TYPE_WOMEN_PANT);
                            storeTypes.put(8, StoreManager.TYPE_WOMEN_SHOES);
                        }
                        byte type = storeTypes.get((int) main.template.type);
                        Store store = StoreManager.getInstance().find(type);
                        ItemStore itemStore = store.stream().filter((t) -> {
                            ItemTemplate template = t.getTemplate();
                            if (store.getType() == StoreManager.TYPE_WEAPON) {
                                if ((main.template.isKiem() && !template.isKiem()) || (main.template.isTieu() && !template.isTieu())
                                        || (main.template.isKunai() && !template.isKunai()) || (main.template.isCung() && !template.isCung())
                                        || (main.template.isDao() && !template.isDao()) || (main.template.isQuat() && !template.isQuat())) {
                                    return false;
                                }
                            }
                            return main.template.type == template.type && template.level == main.template.level + 10;
                        }).findFirst().orElse(null);
                        if (itemStore != null) {
                            boolean isMax = true;
                            boolean isRandom = false;
                            ArrayList<Integer> options_id = new ArrayList<>();
                            Item add = ItemFactory.getInstance().newItem(itemStore.getItemID());
                            add.sys = itemStore.getSys();
                            int giatritang = getGiatritang(getIndexItem(add));
                            add.options.add(new ItemOption(155, 10));
                            add.options.add(new ItemOption(177, giatritang));
                            List<ItemOption> minOptions = itemStore.getMinOptions();
                            List<ItemOption> options = itemStore.getMaxOptions();
                            for (int i = 0; i < options.size(); i++) {
                                ItemOption o = options.get(i);
                                if (im.options.get(im.hasOption(155) ? 2 + i : i).param != o.param) {
                                    isMax = false;
                                    break;
                                }
                            }
                            if (isMax) {
                                for (int i = 0; i < options.size(); i++) {
                                    ItemOption o = options.get(i);
                                    if (im.options.get(im.hasOption(155) ? 2 + i : i).optionTemplate.id != o.optionTemplate.id) {
                                        isRandom = true;
                                        break;
                                    }
                                }
                            } else {
                                isRandom = true;
                            }
                            if (isRandom && isVip) {
                                for (int i = 0; i < main.options.size(); i++) {
                                    options_id.add(main.options.get(i).optionTemplate.id);
                                }
                            }
                            for (int i = 0; i < options.size(); i++) {
                                ItemOption minOption = minOptions.get(i);
                                ItemOption o = options.get(i);
                                int templateId = o.optionTemplate.id;
                                int param = NinjaUtils.nextInt(minOption.param, o.param);
                                if (isMax) {
                                    param = o.param;
                                }
                                param += param / 100 * giatritang;
                                if (o.optionTemplate.type == 7) {
                                    param = o.param;
                                }
                                if (o.optionTemplate.type == 7 || !isRandom && isMax || !options_id.isEmpty() && options_id.contains(templateId) || NinjaUtils.nextInt(100) < 35) {
                                    add.options.add(new ItemOption(templateId, param));
                                }
                            }
                            add.isLock = main.isLock;
                            c.removeItem(im.index, im.getQuantity(), true);
                            c.removeItem(main.index, main.getQuantity(), true);
                            c.addItemToBag(add);
                            c.getService().serverMessage("Nâng cấp thành công");
                        }
                    } else {
                        if (pro == null || NinjaUtils.nextInt(100) < percent_keep[getIndexProtect(pro)]) {
                            Item itemBag = c.bag[main.index];
                            itemBag.getItemOption(155).param--;
                            c.getService().updateInfoMe();
                        }
                        c.getService().serverMessage("Nâng cấp thất bại");
                    }
                }
            } else {
                c.getService().serverMessage("Vật phẩm không hợp lệ");
            }
        } catch (Exception e) {
            System.err.println(e);
        }
        for (int i = 0; i < c.itemSelect.length; i++) {
            c.itemSelect[i] = null;
        }
        c.getService().endDlg(true);
    }


    public static int getIndexItem(Item it) {
        return it.template.level / 10 - 6;
    }

    public static int getIndexProtect(Item it) {
        switch (it.template.id) {
            case 284 -> {
                return 1;
            }
            case 285 -> {
                return 2;
            }
            case 475 -> {
                return 3;
            }
            default -> {
            }
        }
        return 0;
    }

    public static int getGiatritang(int type) {
        int giatritang = NinjaUtils.nextInt(5, 10);
        switch (type) {
            case 1 ->
                giatritang = NinjaUtils.nextInt(10, 15);
            case 2 ->
                giatritang = NinjaUtils.nextInt(15, 25);
            case 3 ->
                giatritang = NinjaUtils.nextInt(25, 35);
            case 4 ->
                giatritang = NinjaUtils.nextInt(35, 45);
            default -> {
            }
        }
        return giatritang;
    }

    public static int getNumCard(int itemTypeTemplate) {
        int numCard = 0;
        switch (itemTypeTemplate) {
            case 0, 3 ->
                numCard = 26;
            case 2, 5 ->
                numCard = 22;
            case 4, 7 ->
                numCard = 18;
            case 6, 9 ->
                numCard = 14;
            case 1, 8 ->
                numCard = 10;
            default -> {
            }
        }
        return numCard;
    }

    public static int getNumCard_2(Item main) {
        int numCard = num_card_up[getIndexItem(main)];
        return numCard;
    }

}
