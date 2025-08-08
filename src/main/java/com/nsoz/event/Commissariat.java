package com.nsoz.event;
import com.nsoz.constants.CMDInputDialog;
import com.nsoz.constants.CMDMenu;
import com.nsoz.constants.ItemName;
import com.nsoz.constants.ItemOptionName;
import static com.nsoz.event.Event.useVipEventItem;
import com.nsoz.event.eventpoint.EventPoint;
import com.nsoz.item.Item;
import com.nsoz.item.ItemFactory;
import com.nsoz.lib.RandomCollection;
import com.nsoz.map.zones.Zone;
import com.nsoz.model.Char;
import com.nsoz.model.InputDialog;
import com.nsoz.model.Menu;
import com.nsoz.option.ItemOption;
import com.nsoz.util.NinjaUtils;

public class Commissariat extends Event {
    private static final int GIO_LUONG_THUC = 0;
    private static final int GIO_THUC_VI = 1;
    private static final int NUOC_EP_DUA_HAU = 2;
    private static final int NUOC_EP_NHO = 3;
    public static final String TOP_FOOD = "food";
    public static final String TOP_CALL_MACRO = "call_macro";

    private RandomCollection<Integer> rd = new RandomCollection<>();
    private RandomCollection<Integer> vipItems = new RandomCollection<>();
    protected RandomCollection<Integer> itemsThrownFromMonsters2;


    public Commissariat(){
        setId(Event.COMMISSARIAT);
        endTime.set(2024, 8, 14, 23, 59, 59);
        keyEventPoint.add(EventPoint.DIEM_TIEU_XAI);
        keyEventPoint.add(TOP_FOOD);
        keyEventPoint.add(TOP_CALL_MACRO);
        itemsThrownFromMonsters.add(5, ItemName.HANH_LA);
        itemsThrownFromMonsters.add(1, ItemName.DUA_HAU);
        itemsThrownFromMonsters.add(3, ItemName.CA_TIM);
        itemsThrownFromMonsters.add(1, ItemName.CU_DAN);
        itemsThrownFromMonsters.add(3, ItemName.CAI_BAP);
        itemsThrownFromMonsters.add(1, ItemName.NHO_TIM);
        itemsThrownFromMonsters.add(1, ItemName.BAP_NGO);
        itemsThrownFromMonsters.add(3, ItemName.CA_CHUA);
        itemsThrownFromMonsters.add(10, -1);

        itemsRecFromGoldItem.add(1, ItemName.HOA_KY_LAN);
        itemsRecFromGoldItem.add(1, ItemName.SHIRAIJI);
        itemsRecFromGoldItem.add(1, ItemName.HAJIRO);
        itemsRecFromGoldItem.add(2, ItemName.BACH_HO);
        itemsRecFromGoldItem.add(2, ItemName.LAN_SU_VU);
        itemsRecFromGoldItem.add(1, ItemName.PET_UNG_LONG);
        itemsRecFromGoldItem.add(2, ItemName.GAY_TRAI_TIM);
        itemsRecFromGoldItem.add(2, ItemName.GAY_MAT_TRANG);
        itemsRecFromGoldItem.add(15, ItemName.DA_DANH_VONG_CAP_1);
        itemsRecFromGoldItem.add(12, ItemName.DA_DANH_VONG_CAP_2);
        itemsRecFromGoldItem.add(9, ItemName.DA_DANH_VONG_CAP_3);
        itemsRecFromGoldItem.add(7, ItemName.DA_DANH_VONG_CAP_4);
        itemsRecFromGoldItem.add(5, ItemName.DA_DANH_VONG_CAP_5);
        itemsRecFromGoldItem.add(15, ItemName.VIEN_LINH_HON_CAP_1);
        itemsRecFromGoldItem.add(12, ItemName.VIEN_LINH_HON_CAP_2);
        itemsRecFromGoldItem.add(9, ItemName.VIEN_LINH_HON_CAP_3);
        itemsRecFromGoldItem.add(7, ItemName.VIEN_LINH_HON_CAP_4);
        itemsRecFromGoldItem.add(5, ItemName.VIEN_LINH_HON_CAP_5);

        itemsRecFromGold2Item.add(5, ItemName.TA_LINH_MA);
        itemsRecFromGold2Item.add(5, ItemName.PHONG_THUONG_MA);
        itemsRecFromGold2Item.add(5, ItemName.XICH_TU_MA);
        itemsRecFromGold2Item.add(2, ItemName.MAT_NA_SHIN_AH);
        itemsRecFromGold2Item.add(2, ItemName.MAT_NA_VO_DIEN);
        itemsRecFromGold2Item.add(2, ItemName.MAT_NA_ONI);
        itemsRecFromGold2Item.add(2, ItemName.MAT_NA_KUMA);
        itemsRecFromGold2Item.add(2, ItemName.MAT_NA_INU);

        vipItems.add(1, ItemName.TA_LINH_MA);
        vipItems.add(1, ItemName.PHONG_THUONG_MA);
        vipItems.add(1, ItemName.XICH_TU_MA);
        vipItems.add(2, ItemName.MAT_NA_SHIN_AH);
        vipItems.add(2, ItemName.MAT_NA_VO_DIEN);
        vipItems.add(2, ItemName.MAT_NA_ONI);
        vipItems.add(2, ItemName.MAT_NA_KUMA);
        vipItems.add(2, ItemName.MAT_NA_INU);
        vipItems.add(2, ItemName.HAKAIRO_YOROI);
        vipItems.add(2, ItemName.LAN_SU_VU);

    }
    public void useItem(Char _char, Item item) {
        switch (item.id) {
            case ItemName.GIO_LUONG_THUC:
                if (_char.getSlotNull() == 0) {
                    _char.warningBagFull();
                    return;
                }
                useEventItem(_char, item.id, itemsRecFromCoinItem);
                break;
            case ItemName.GIO_THUC_VI:
                if (_char.getSlotNull() == 0) {
                    _char.warningBagFull();
                    return;
                }
                useEventItem(_char, item.id, itemsRecFromGoldItem);
                break;
            case ItemName.GAY_PHEP:
            case ItemName.CHOI_BAY:
                if (_char.getSlotNull() == 0) {
                    _char.warningBagFull();
                    return;
                }
                useVipEventItem(_char, item.id == ItemName.GAY_PHEP ? 1 : 2, vipItems);
                _char.removeItem(item.index, 1, true);
                break;
        }
    }

    @Override
    public void initStore() {

    }

    @Override
    public void action(Char p, int type, int amount) {
        if (isEnded()){
            p.serverMessage("Sự kiện đã kết thúc");
            return;
        }
        switch (type){
            case GIO_LUONG_THUC:
                makeFood(p, amount);
                break;
            case GIO_THUC_VI:
                makeCallMacro(p, amount);
                break;
            case NUOC_EP_DUA_HAU:
                makeProgressJuice(p, amount);
                break;
            case NUOC_EP_NHO:
                makeGrapeJuice(p, amount);
                break;
        }
    }
    public void makeFood(Char p, int amount){
        int [][] itemRequires = new int[][]{{ItemName.BAP_NGO, 2}, {ItemName.CA_CHUA, 3}, {ItemName.HANH_LA, 5}};
        int itemIdReceive = ItemName.GIO_LUONG_THUC;
        boolean isDone = makeEventItem(p, amount, itemRequires, 20, 0,0 , itemIdReceive);
        if (isDone){
            p.getEventPoint().addPoint(EventPoint.DIEM_TIEU_XAI, amount);
        }
    }
    public void makeCallMacro (Char p, int amount){
        int [][] itemRequires = new int[][]{{ItemName.CAI_BAP, 2}, {ItemName.CA_TIM, 3}, {ItemName.CU_DAN, 5}};
        int itemIdReceive = ItemName.GIO_THUC_VI;
        makeEventItem(p, amount, itemRequires, 0, 100000,0 , itemIdReceive);
    }
    public void makeProgressJuice(Char p, int amount){
        int [][] itemRequires = new int[][]{{ItemName.DUA_HAU, 50}};
        int itemIdReceive = ItemName.NUOC_EP_DUA_HAU;
        makeEventItem(p, amount, itemRequires, 0, 0,0 , itemIdReceive);
    }
    public void makeGrapeJuice(Char p, int amount){
        int [][] itemRequires = new int[][]{{ItemName.NHO_TIM, 100}};
        int itemIdReceive = ItemName.NUOC_EP_NHO;
        makeEventItem(p, amount, itemRequires, 0, 0,0 , itemIdReceive);
    }

    @Override
    public void menu(Char p) {
        if (!isEnded()) {
            p.menus.add(new Menu(CMDMenu.EXECUTE, "Làm Giỏ Lương Thực", () -> {
                p.setInput(new InputDialog(CMDInputDialog.EXECUTE, "Giỏ Lương Thực", () -> {
                    InputDialog input = p.getInput();
                    try {
                        int number = input.intValue();
                        action(p, GIO_LUONG_THUC, number);
                    } catch (Exception e) {
                        if (!input.isEmpty()) {
                            p.inputInvalid();
                        }
                    }
                }));
                p.getService().showInputDialog();
            }));
            p.menus.add(new Menu(CMDMenu.EXECUTE, "Làm Giỏ Thực Vĩ", () -> {
                p.setInput(new InputDialog(CMDInputDialog.EXECUTE, "Giỏ Thực Vĩ", () -> {
                    InputDialog input = p.getInput();
                    try {
                        int number = input.intValue();
                        action(p, GIO_THUC_VI, number);
                    } catch (Exception e) {
                        if (!input.isEmpty()) {
                            p.inputInvalid();
                        }
                    }
                }));
                p.getService().showInputDialog();
            }));
            p.menus.add(new Menu(CMDMenu.EXECUTE, "Đổi Nước Ép Dưa Hấu", () -> {
                p.setInput(new InputDialog(CMDInputDialog.EXECUTE, "Nước Ép Dưa Hấu", () -> {
                    InputDialog input = p.getInput();
                    try {
                        int number = input.intValue();
                        action(p, NUOC_EP_DUA_HAU, number);
                    } catch (Exception e) {
                        if (!input.isEmpty()) {
                            p.inputInvalid();
                        }
                    }
                }));
                p.getService().showInputDialog();
            }));
            p.menus.add(new Menu(CMDMenu.EXECUTE, "Đổi Nước Ép Nho", () -> {
                p.setInput(new InputDialog(CMDInputDialog.EXECUTE, "Nước Ép Nho", () -> {
                    InputDialog input = p.getInput();
                    try {
                        int number = input.intValue();
                        action(p, NUOC_EP_NHO, number);
                    } catch (Exception e) {
                        if (!input.isEmpty()) {
                            p.inputInvalid();
                        }
                    }
                }));
                p.getService().showInputDialog();
            }));
            p.menus.add(new Menu(CMDMenu.EXECUTE, "Đua TOP", () -> {
                p.menus.clear();
                p.menus.add(new Menu(CMDMenu.EXECUTE, "Hộp Ma Quỷ", () -> {
                    viewTop(p, TOP_FOOD, "Hộp Ma Quỷ", "%d. %s đã mở %s hộp ma quỷ");
                }));
                p.menus.add(new Menu(CMDMenu.EXECUTE, "Phần Thưởng", () -> {
                    StringBuilder sb = new StringBuilder();
                    sb.append("Top 1:").append("\n");
                    sb.append("- Xích Tử Mã v.v MCS\n");
                    sb.append("- SHIRAIJI/HAJIRO v.v MCS\n");
                    sb.append("- 3 rương huyền bí\n");
                    sb.append("- 10 pháp khí\n\n");
                    sb.append("Top 2:").append("\n");
                    sb.append("- Xích Tử Mã v.v\n");
                    sb.append("- SHIRAIJI/HAJIRO v.v\n");
                    sb.append("- 1 rương huyền bí\n");
                    sb.append("- 5 pháp khí\n\n");
                    sb.append("Top 3 - 5:").append("\n");
                    sb.append("- Xích Tử Mã 3 tháng\n");
                    sb.append("- SHIRAIJI/HAJIRO 3 tháng\n");
                    sb.append("- 2 rương bạch ngân\n");
                    sb.append("- 3 pháp khí\n\n");
                    sb.append("Top 6 - 10:").append("\n");
                    sb.append("- Xích Tử Mã 1 tháng\n");
                    sb.append("- 1 rương bạch ngân\n");
                    p.getService().showAlert("Phần thưởng", sb.toString());
                }));
                if (isEnded()) {
                    int ranking = getRanking(p, TOP_FOOD);
                    if (ranking <= 10 && p.getEventPoint().getRewarded(TOP_FOOD) == 0) {
                        p.menus.add(new Menu(CMDMenu.EXECUTE, String.format("Nhận Thưởng TOP %d", ranking), () -> {
                            receiveReward(p, TOP_FOOD);
                        }));
                    }
                }
                p.getService().openUIMenu();
            }));
            p.menus.add(new Menu(CMDMenu.EXECUTE, "Hướng dẫn", () -> {
                StringBuilder sb = new StringBuilder();
                sb.append("- Điểm tiêu xài: ")
                        .append(NinjaUtils.getCurrency(p.getEventPoint().getPoint(EventPoint.DIEM_TIEU_XAI))).append("\n");
                sb.append("- Cách làm Giỏ lương thực: 5 hành lá + 2 bắp ngo + 3 cà chua + 100.000 xu.").append("\n");
                sb.append("- Cách làm Giỏ thực vĩ: 2 bắp cải + 3 cà tím + 5 củ dền + 20 lượng.").append("\n");
                sb.append("- Cách làm Nước ép dưa hấu : 50 Dưa hấu.").append("\n");
                sb.append("- Cách làm nước ép nho: 100 nho tím.").append("\n");
                p.getService().showAlert("Hướng Dẫn", sb.toString());
            }));
        }
    }

    public void receiveReward(Char p, String key) {
        int ranking = getRanking(p, key);
        if (ranking > 10) {
            p.getService().serverDialog("Bạn không đủ điều kiện nhận phần thưởng");
            return;
        }
        if (p.getEventPoint().getRewarded(key) == 1) {
            p.getService().serverDialog("Bạn đã nhận phần thưởng rồi");
            return;
        }
        if (p.getSlotNull() < 10) {
            p.getService().serverDialog("Bạn cần để hành trang trống tối thiểu 10 ô");
            return;
        }

        Item mount = ItemFactory.getInstance().newItem(ItemName.XICH_TU_MA);
        Item choiBay = ItemFactory.getInstance().newItem(ItemName.CHOI_BAY);
        int maskId = p.gender == 1 ? ItemName.SHIRAIJI : ItemName.HAJIRO;
        Item mask = ItemFactory.getInstance().newItem(maskId);

        if (ranking == 1) {
            mount.options.add(new ItemOption(ItemOptionName.NE_DON_ADD_POINT_TYPE_1, 200));
            mount.options.add(new ItemOption(ItemOptionName.CHINH_XAC_ADD_POINT_TYPE_1, 100));
            mount.options.add(new ItemOption(ItemOptionName.TAN_CONG_KHI_DANH_CHI_MANG_POINT_PERCENT_TYPE_1, 100));
            mount.options.add(new ItemOption(ItemOptionName.CHI_MANG_ADD_POINT_TYPE_1, 100));
            mount.options.add(new ItemOption(ItemOptionName.CONG_THEM_TIEM_NANG_ADD_POINT_PERCENT_TYPE_0, 20));
            mount.options.add(new ItemOption(ItemOptionName.TAN_CONG_ADD_POINT_PERCENT_TYPE_8, 20));

            mask.options.add(new ItemOption(125, 3000));
            mask.options.add(new ItemOption(117, 3000));
            mask.options.add(new ItemOption(94, 10));
            mask.options.add(new ItemOption(136, 20));
            mask.options.add(new ItemOption(127, 10));
            mask.options.add(new ItemOption(130, 10));
            mask.options.add(new ItemOption(131, 10));

            choiBay.setQuantity(10);
            p.addItemToBag(choiBay);
            for (int i = 0; i < 3; i++) {
                Item mysteryChest = ItemFactory.getInstance().newItem(ItemName.RUONG_HUYEN_BI);
                p.addItemToBag(mysteryChest);
            }
        } else if (ranking == 2) {
            choiBay.setQuantity(5);
            p.addItemToBag(choiBay);
            Item mysteryChest = ItemFactory.getInstance().newItem(ItemName.RUONG_HUYEN_BI);
            p.addItemToBag(mysteryChest);
        } else if (ranking >= 3 && ranking <= 5) {
            mount.expire = System.currentTimeMillis() + 86400000 * 90;
            choiBay.setQuantity(3);
            p.addItemToBag(choiBay);
            for (int i = 0; i < 2; i++) {
                Item blueChest = ItemFactory.getInstance().newItem(ItemName.RUONG_HUYEN_BI);
                p.addItemToBag(blueChest);
            }
        } else {
            mount.expire = System.currentTimeMillis() + 86400000 * 30;
            Item blueChest = ItemFactory.getInstance().newItem(ItemName.RUONG_HUYEN_BI);
            p.addItemToBag(blueChest);
        }

        p.addItemToBag(mount);
        p.addItemToBag(mask);

        p.getEventPoint().setRewarded(key, 1);
    }
    @Override
    public void initMap(Zone zone) {

    }
}
