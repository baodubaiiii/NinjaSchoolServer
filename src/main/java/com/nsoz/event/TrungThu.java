
package com.nsoz.event;

import com.nsoz.constants.CMDInputDialog;
import com.nsoz.constants.CMDMenu;
import com.nsoz.constants.ConstTime;
import com.nsoz.constants.ItemName;
import com.nsoz.constants.ItemOptionName;
import com.nsoz.constants.MapName;
import com.nsoz.constants.NpcName;
import com.nsoz.db.jdbc.DbManager;
import com.nsoz.effect.Effect;
import com.nsoz.effect.EffectAutoDataManager;
import static com.nsoz.event.Event.useVipEventItem;
import static com.nsoz.event.TrungThu.EXPIRE_30_DAY;
import static com.nsoz.event.TrungThu.EXPIRE_7_DAY;
import static com.nsoz.event.TrungThu.HOA_PHUC_SINH;
import static com.nsoz.event.TrungThu.TOP_BANH_TRUNG_THU;
import static com.nsoz.event.TrungThu.TOP_LONG_DEN;
import com.nsoz.event.eventpoint.EventPoint;
import com.nsoz.item.Item;
import com.nsoz.item.ItemFactory;
import com.nsoz.item.ItemManager;
import com.nsoz.lib.RandomCollection;
import com.nsoz.map.Map;
import com.nsoz.map.Tree;
import com.nsoz.map.zones.Zone;
import com.nsoz.model.Char;
import com.nsoz.model.InputDialog;
import com.nsoz.model.Menu;
import com.nsoz.model.RandomItem;
import com.nsoz.npc.Npc;
import com.nsoz.npc.NpcFactory;
import com.nsoz.option.ItemOption;
import com.nsoz.server.Config;
import com.nsoz.server.LeakAwareConnection;
import com.nsoz.store.ItemStore;
import com.nsoz.store.StoreManager;
import com.nsoz.util.NinjaUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;


public class TrungThu extends Event {

    private static final int DOI_BACH_HO = 0;
    private static final int VU_KHI_THOI_TRANG_7_NGAY = 1;
    private static final int VU_KHI_THOI_TRANG_30_NGAY = 2;
    private static final int QUA_DAC_BIET = 9;
    private static final int BANH_THAP_CAM = 3;
    private static final int BANH_DEO = 4;
    private static final int BANH_DAU_XANH = 5;
    private static final int BANH_PIA = 6;
    private static final int HOP_BANH_THUONG = 7;
    private static final int HOP_BANH_THUONG_HANG = 8;
    public static final int HOA_PHUC_SINH = 9;

    public static final String TOP_LONG_DEN = "release_lanterns";
    public static final String TOP_BANH_TRUNG_THU = "use_moon_cake";

    public static final long EXPIRE_7_DAY = 604800000L;
    public static final long EXPIRE_30_DAY = 2592000000L;

    public TrungThu() {
        setId(Event.TRUNG_THU);
        Config config = Config.getInstance();
        int year = config.getYear();
        int month = config.getMonth();
        int day = config.getDay();
        int hour = config.getHour();
        int minute = config.getMinute();
        int second = config.getSecond();
        endTime.set(year, month, day, hour, minute, second);
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection())) {
            String query = "SELECT `data` FROM `item_roi` WHERE `name_event` = ? AND `name_data` = ?";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, "event_TrungThu");
                stmt.setString(2, "TRUNG_THU");
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        String data = rs.getString("data");
                        JSONArray js = (JSONArray) JSONValue.parse(data);
                        for (int i = 0; i < js.size(); i++) {
                            JSONObject job1 = (JSONObject) JSONValue.parse(js.get(i).toString());
                            double percent = Double.parseDouble(job1.get("percent").toString());
                            int id = Integer.parseInt(job1.get("id").toString());
                            itemsThrownFromMonsters.add(percent, id);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        keyEventPoint.add(TOP_LONG_DEN);
        keyEventPoint.add(TOP_BANH_TRUNG_THU);
    }

    @Override
    public void useItem(Char _char, Item item) {
        if (item.id == ItemName.HOP_BANH_THUONG_HANG) {
            if (_char.getSlotNull() == 0) {
                _char.warningBagFull();
                return;
            }
            int indexUI = _char.getIndexItemByIdInBag(ItemName.HOP_BANH_THUONG_HANG);
            if (indexUI == -1) {
                _char.serverMessage("Không có item.");
                return;
            }
            _char.addExp(NinjaUtils.nextInt(500000, 5000000));
            RandomCollection<Integer> rand = RandomItem.HOP_BANH_THUONG_HANG;
            int id = rand.next();
            Item itm = ItemFactory.getInstance().newItem(id);
            itm.initExpire();
            _char.addItemToBag(itm);
            _char.removeItem(indexUI, 1, true);
            return;
        }
        if (item.id == ItemName.HOP_BANH_THUONG) {
            if (_char.getSlotNull() == 0) {
                _char.warningBagFull();
                return;
            }
            int indexUI = _char.getIndexItemByIdInBag(ItemName.HOP_BANH_THUONG);
            if (indexUI == -1) {
                _char.serverMessage("Không có item.");
                return;
            }
            _char.addExp(NinjaUtils.nextInt(100000, 2000000));
            RandomCollection<Integer> rand = RandomItem.HOP_BANH_THUONG;
            int id = rand.next();
            Item itm = ItemFactory.getInstance().newItem(id);
            itm.initExpire();
            _char.addItemToBag(itm);
            _char.removeItem(indexUI, 1, true);
            return;
        }

        if (item.id == ItemName.HOP_DIEM) {
            if (_char.getSlotNull() == 0) {
                _char.warningBagFull();
                return;
            }
            Npc npc = _char.zone.getNpc(NpcName.LONG_DEN_2);
            if (npc == null) {
                _char.serverMessage("Hãy đi tìm Lồng Đèn để sử dụng.");
                return;
            }
            int distance = NinjaUtils.getDistance(npc.cx, npc.cy, _char.x, _char.y);
            if (distance > 100) {
                _char.serverMessage("Hãy đi tìm Lồng Đèn để sử dụng.");
                return;
            }
        }
    }

    @Override
    public void action(Char p, int type, int amount) {
        switch (type) {
            case BANH_THAP_CAM:
                banhThapCam(p, amount);
                break;
            case BANH_DAU_XANH:
                banhDauXanh(p, amount);
                break;
            case BANH_DEO:
                banhDeo(p, amount);
                break;
            case BANH_PIA:
                banhPia(p, amount);
                break;
            case HOP_BANH_THUONG:
                hopBanhThuong(p, amount);
                break;
            case HOP_BANH_THUONG_HANG:
                hopBanhThuongHang(p, amount);
                break;
            case HOA_PHUC_SINH:
                hoaPhucSinh(p, amount);
                break;
            case DOI_BACH_HO:
                doiBachHo(p);
                break;
            case VU_KHI_THOI_TRANG_7_NGAY:
                doiVuKhiThoiTrang(p, ItemName.BANH_TRUNG_THU_PHONG_LOI, 10, EXPIRE_7_DAY);
                break;
            case VU_KHI_THOI_TRANG_30_NGAY:
                doiVuKhiThoiTrang(p, ItemName.BANH_TRUNG_THU_BANG_HOA, 20, EXPIRE_30_DAY);
                break;
        }
    }

    public void doiBachHo(Char p) {
        int amount = 10;
        List<Item> list = p.getListItemByID(ItemName.BANH_TRUNG_THU_PHONG_LOI);
        if (list.size() < amount) {
            p.getService().npcChat(NpcName.TIEN_NU, "Không đủ Bánh trung thu phong lôi");
            return;
        }

        for (Item item : list.subList(0, amount)) {
            p.removeItem(item.index, 1, true);
        }
        Item item = ItemFactory.getInstance().newItem(ItemName.BACH_HO);
        item.setQuantity(1);
        item.isLock = false;
        item.expire = System.currentTimeMillis() + EXPIRE_30_DAY;
        p.addItemToBag(item);
    }

    public void doiVuKhiThoiTrang(Char p, int itemID, int amount, long expire) {
        List<Item> list = p.getListItemByID(itemID);
        if (list.size() < amount) {
            p.getService().npcChat(NpcName.TIEN_NU, "Không đủ " + ItemManager.getInstance().getItemName(itemID));
            return;
        }

        for (Item item : list.subList(0, amount)) {
            p.removeItem(item.index, 1, true);
        }

        if (p.gender == 1) {
            itemID = ItemName.GAY_MAT_TRANG;
        } else {
            itemID = ItemName.GAY_TRAI_TIM;
        }
        Item item = ItemFactory.getInstance().newItem(itemID);
        item.setQuantity(1);
        item.isLock = false;
        if (expire == -1) {
            item.expire = -1;
        } else {
            item.expire = System.currentTimeMillis() + expire;
        }
        p.addItemToBag(item);
    }

    public void banhThapCam(Char p, int amount) {
        int[][] itemRequires = new int[][]{{ItemName.BOT_MI, 10}, {ItemName.TRUNG, 5}, {ItemName.HAT_SEN, 5}, {ItemName.DUONG, 5}, {ItemName.MUT, 5}};
        int itemIdReceive = ItemName.BANH_THAP_CAM;
        makeEventItem(p, amount, itemRequires, 0, 0, 15000, itemIdReceive);
    }

    public void banhDeo(Char p, int amount) {
        int[][] itemRequires = new int[][]{{ItemName.BOT_MI, 10}, {ItemName.DUONG, 5}, {ItemName.HAT_SEN, 5}, {ItemName.MUT, 5}};
        int itemIdReceive = ItemName.BANH_DEO;
        makeEventItem(p, amount, itemRequires, 0, 0, 15000, itemIdReceive);
    }

    public void banhDauXanh(Char p, int amount) {
        int[][] itemRequires = new int[][]{{ItemName.BOT_MI, 10}, {ItemName.TRUNG, 5}, {ItemName.DUONG, 5}, {ItemName.DAU_XANH, 5}};
        int itemIdReceive = ItemName.BANH_DAU_XANH;
        makeEventItem(p, amount, itemRequires, 0, 0, 15000, itemIdReceive);
    }

    public void banhPia(Char p, int amount) {
        int[][] itemRequires = new int[][]{{ItemName.BOT_MI, 10}, {ItemName.TRUNG, 5}, {ItemName.DUONG, 5}, {ItemName.DAU_XANH, 5}};
        int itemIdReceive = ItemName.BANH_PIA;
        makeEventItem(p, amount, itemRequires, 0, 0, 15000, itemIdReceive);
    }

    public void hopBanhThuong(Char p, int amount) {
        int[][] itemRequires = new int[][]{{ItemName.GIAY_GOI_THUONG, 1}, {ItemName.BANH_THAP_CAM, 1}, {ItemName.BANH_DEO, 1}, {ItemName.BANH_DAU_XANH, 1}, {ItemName.BANH_PIA, 1}};
        int itemIdReceive = ItemName.HOP_BANH_THUONG;
        makeEventItem(p, amount, itemRequires, 0, 0, 0, itemIdReceive);
    }

    public void hopBanhThuongHang(Char p, int amount) {
        int[][] itemRequires = new int[][]{{ItemName.GIAY_GOI_CAO_CAP, 1}, {ItemName.BANH_THAP_CAM, 1}, {ItemName.BANH_DEO, 1}, {ItemName.BANH_DAU_XANH, 1}, {ItemName.BANH_PIA, 1}};
        int itemIdReceive = ItemName.HOP_BANH_THUONG_HANG;
        boolean isDone = makeEventItem(p, amount, itemRequires, 0, 0, 0, itemIdReceive);
        if (isDone) {
        p.getEventPoint().addPoint(TrungThu.TOP_BANH_TRUNG_THU, amount);
        }
    }

    public void doiHoaPhucSinh(Char p, int type) {
        int point = type == 1 ? 5000 : 20000;
        if (p.getEventPoint().getPoint(EventPoint.DIEM_TIEU_XAI) < point) {
            p.getService().npcChat(NpcName.TIEN_NU,
                    "Ngươi cần tối thiểu " + NinjaUtils.getCurrency(point) + " điểm sự kiện mới có thể đổi được vật này.");
            return;
        }

        if (p.getSlotNull() == 0) {
            p.getService().npcChat(NpcName.TIEN_NU, p.language.getString("BAG_FULL"));
            return;
        }

        Item item = ItemFactory.getInstance().newItem(type == 1 ? ItemName.HOA_THIEN_DIEU : ItemName.HOA_DA_YEN);
        p.addItemToBag(item);
        p.getEventPoint().subPoint(EventPoint.DIEM_TIEU_XAI, point);
    }

    public void hoaPhucSinh(Char _char, int itemId) {
        if (_char.getSlotNull() == 0) {
            _char.warningBagFull();
            return;
        }

        int itemIndex = _char.getIndexItemByIdInBag(itemId);

        if (itemIndex != -1) {
            RandomCollection<Integer> rc = RandomItem.LINH_VAT;
            useVipEventItem(_char, itemId == ItemName.HOA_THIEN_DIEU ? 1 : 2, rc);
            _char.removeItem(itemIndex, 1, true);
        } else {
            _char.getService().npcChat((short) NpcName.KIRIKO, "Hãy tìm đúng loài hoa rồi đến gặp ta");
        }
    }

    public void escortFinish(Char p) {
        RandomCollection<Integer> rc = itemsRecFromGold2Item;
        p.addExp(5000000);
        int itemId = rc.next();
        Item itm = ItemFactory.getInstance().newItem(itemId);
        itm.initExpire();
        if (itm.id == ItemName.THONG_LINH_THAO) {
            itm.setQuantity(NinjaUtils.nextInt(5, 10));
        }
        p.addItemToBag(itm);
    }

    @Override
    public void menu(Char p) {
        p.menus.clear();
        p.menus.add(new Menu(CMDMenu.EXECUTE, "Làm bánh", () -> {
            p.menus.clear();
            p.menus.add(new Menu(CMDMenu.EXECUTE, "Bánh Thập Cẩm", () -> {
                p.setInput(new InputDialog(CMDInputDialog.EXECUTE, "Bánh Thập Cẩm", () -> {
                    InputDialog input = p.getInput();
                    try {
                        int number = input.intValue();
                        action(p, BANH_THAP_CAM, number);
                    } catch (Exception e) {
                        if (!input.isEmpty()) {
                            p.inputInvalid();
                        }
                    }
                }));
                p.getService().showInputDialog();
            }));
            p.menus.add(new Menu(CMDMenu.EXECUTE, "Bánh Dẻo", () -> {
                p.setInput(new InputDialog(CMDInputDialog.EXECUTE, "Bánh Dẻo", () -> {
                    InputDialog input = p.getInput();
                    try {
                        int number = input.intValue();
                        action(p, BANH_DEO, number);
                    } catch (Exception e) {
                        if (!input.isEmpty()) {
                            p.inputInvalid();
                        }
                    }
                }));
                p.getService().showInputDialog();
            }));
            p.menus.add(new Menu(CMDMenu.EXECUTE, "Bánh Đậu xanh", () -> {
                p.setInput(new InputDialog(CMDInputDialog.EXECUTE, "Bánh Đậu xanh", () -> {
                    InputDialog input = p.getInput();
                    try {
                        int number = input.intValue();
                        action(p, BANH_DAU_XANH, number);
                    } catch (Exception e) {
                        if (!input.isEmpty()) {
                            p.inputInvalid();
                        }
                    }
                }));
                p.getService().showInputDialog();

            }));
            p.menus.add(new Menu(CMDMenu.EXECUTE, "Bánh Pía", () -> {
                p.setInput(new InputDialog(CMDInputDialog.EXECUTE, "Bánh Pía", () -> {
                    InputDialog input = p.getInput();
                    try {
                        int number = input.intValue();
                        action(p, BANH_PIA, number);
                    } catch (Exception e) {
                        if (!input.isEmpty()) {
                            p.inputInvalid();
                        }
                    }
                }));
                p.getService().showInputDialog();
            }));
            p.getService().openUIMenu();
        }));
        p.menus.add(new Menu(CMDMenu.EXECUTE, "Làm hộp bánh", () -> {
            p.menus.clear();
            p.menus.add(new Menu(CMDMenu.EXECUTE, "Hộp bánh thường", () -> {
                p.setInput(new InputDialog(CMDInputDialog.EXECUTE, "Hộp bánh thường", () -> {
                    InputDialog input = p.getInput();
                    try {
                        int number = input.intValue();
                        action(p, HOP_BANH_THUONG, number);
                    } catch (Exception e) {
                        if (!input.isEmpty()) {
                            p.inputInvalid();
                        }
                    }
                }));
                p.getService().showInputDialog();
            }));
            p.menus.add(new Menu(CMDMenu.EXECUTE, "Hộp bánh thượng hạng", () -> {
                p.setInput(new InputDialog(CMDInputDialog.EXECUTE, "Hộp bánh thượng hạng", () -> {
                    InputDialog input = p.getInput();
                    try {
                        int number = input.intValue();
                        action(p, HOP_BANH_THUONG_HANG, number);
                    } catch (Exception e) {
                        if (!input.isEmpty()) {
                            p.inputInvalid();
                        }
                    }
                }));
                p.getService().showInputDialog();
            }));
            p.getService().openUIMenu();
        }));
        p.menus.add(new Menu(CMDMenu.EXECUTE, "Đổi quà", () -> {
            p.menus.clear();
            p.menus.add(new Menu(CMDMenu.EXECUTE, "Bạch hổ 30 ngày", () -> {
                action(p, DOI_BACH_HO, 1);
            }));
            p.menus.add(new Menu(CMDMenu.EXECUTE, "Vũ khí thời trang 7 ngày", () -> {
                action(p, VU_KHI_THOI_TRANG_7_NGAY, 1);
            }));
            p.menus.add(new Menu(CMDMenu.EXECUTE, "Vũ khí thời trang 30 ngày", () -> {
                action(p, VU_KHI_THOI_TRANG_30_NGAY, 1);
            }));
            p.getService().openUIMenu();
        }));
        p.menus.add(new Menu(CMDMenu.EXECUTE, "Đổi lồng đèn", () -> {
            p.menus.clear();
            p.menus.add(new Menu(CMDMenu.EXECUTE, "5tr xu", () -> {
                p.setCommandBox(Char.DOI_LONG_DEN_XU);
                List<Item> list = p.getListItemByID(ItemName.LONG_DEN_TRON, ItemName.LONG_DEN_CA_CHEP, ItemName.LONG_DEN_MAT_TRANG, ItemName.LONG_DEN_NGOI_SAO);
                p.getService().openUIShopTrungThu(list, "Đổi lồng đèn 5tr xu", "Đổi (5tr xu)");
            }));
            p.menus.add(new Menu(CMDMenu.EXECUTE, "10 lượng", () -> {
                p.setCommandBox(Char.DOI_LONG_DEN_LUONG);
                List<Item> list = p.getListItemByID(ItemName.LONG_DEN_TRON, ItemName.LONG_DEN_CA_CHEP, ItemName.LONG_DEN_MAT_TRANG, ItemName.LONG_DEN_NGOI_SAO);
                p.getService().openUIShopTrungThu(list, "Đổi lồng đèn 10 lượng", "Đổi (10l)");
            }));
            p.getService().openUIMenu();
        }));

        p.menus.add(new Menu(CMDMenu.EXECUTE, "Hoa phục sinh", () -> {
            p.menus.clear();
            p.menus.add(new Menu(CMDMenu.EXECUTE, "Hoa thiên diệu", () -> {
                doiHoaPhucSinh(p, 1);
            }));
            p.menus.add(new Menu(CMDMenu.EXECUTE, "Hoa dạ yến", () -> {
                doiHoaPhucSinh(p, 2);
            }));
            p.menus.add(new Menu(CMDMenu.EXECUTE, "Điểm sự kiện", () -> {
                p.getService().showAlert("Hướng dẫn", "- Điểm sự kiện: " + NinjaUtils.getCurrency(p.getEventPoint().getPoint(EventPoint.DIEM_TIEU_XAI))
                        + "\n\nBạn có thể quy đổi điểm sự kiện như sau\n- Hoa thiên diệu: 5.000 điểm\n- Hoa dạ yến: 20.000 điểm\n");
            }));
            p.getService().openUIMenu();
        }));

        p.menus.add(new Menu(CMDMenu.EXECUTE, "Đua Top", () -> {
            p.menus.clear();
            p.menus.add(new Menu(CMDMenu.EXECUTE, "Thả Lồng Đèn", () -> {
                viewTop(p, TOP_LONG_DEN, "Thả Lồng Đèn", "%d. %s đã thả %s lồng đèn");
            }));
            p.menus.add(new Menu(CMDMenu.EXECUTE, "Bánh Trung Thu", () -> {
                viewTop(p, TOP_BANH_TRUNG_THU, "Bánh Trung Thu", "%d. %s đã sử dụng %s bánh trung thu");
            }));
            p.getService().openUIMenu();
        }));

        p.menus.add(new Menu(CMDMenu.EXECUTE, "Hướng dẫn", () -> {
            StringBuilder sb = new StringBuilder();
            sb.append("- Trong quá trình diễn ra sự kiện các ninja có level từ 30 trở lên đánh quái +- 7 level sẽ có tỉ lệ nhận được các nguyên liệu khóa sau:").append("\n");
            sb.append("+ Bột mì").append("\n");
            sb.append("+ Trứng").append("\n");
            sb.append("+ Hạt sen").append("\n");
            sb.append("+ Đường").append("\n");
            sb.append("+ Đậu xanh").append("\n");
            sb.append("+ Mứt").append("\n");

            sb.append("- Dùng Thiên nhãn phù hay Khai nhãn phù có thể tăng tỉ lệ rơi nguyên liệu").append("\n");
            sb.append("- Khi đã có đủ nguyên liệu các bạn có thể đến các làng gặp NPC Tiên Nữ để làm ra những chiếc bánh trung thu thơm ngon với công thức như sau:").append("\n");
            sb.append("* Bánh Thập Cẩm = 10 Bột + 5 Trứng + 5 Hạt sen + 5 Đường + 5 Mứt + yên").append("\n");
            sb.append("* Bánh Dẻo = 10 Bột + 5 Hạt sen + 5 Đường + 5 Mứt + yên").append("\n");
            sb.append("* Bánh Đậu xanh = 10 Bột + 5 Trứng + 5 Đường + 5 Đậu xanh + yên").append("\n");
            sb.append("* Bánh Pía = 10 Bột + 5 Trứng + 5 Đường + 5 Đậu xanh + yên").append("\n");

            sb.append("- Bánh trung thu khóa").append("\n");
            sb.append("- Tôi sẽ thu mỗi bạn một ít Yên cho tiền công làm bánh.").append("\n");

            sb.append("* Hộp bánh thường = 4 loại bánh + 1 giấy gói thường.").append("\n");
            sb.append("* Hộp bánh thượng hạng = 4 loại bánh + 1 giấy gói cao cấp. Có thể giao dịch").append("\n");

            sb.append("1 giấy gói thường bán ở Tabemono . Có thể giao dịch").append("\n");
            sb.append("1 giấy gói cao cấp bán ở Goosho").append("\n");
            p.getService().showAlert("Hướng dẫn", sb.toString());
        }));
    }

    @Override
    public void initStore() {
        StoreManager.getInstance().addItem((byte) StoreManager.TYPE_MISCELLANEOUS, ItemStore.builder()
                .id(1999)
                .itemID(ItemName.GIAY_GOI_CAO_CAP)
                .gold(30)
                .expire(ConstTime.WEEK)
                .build());
        StoreManager.getInstance().addItem((byte) StoreManager.TYPE_MISCELLANEOUS, ItemStore.builder()
                .id(2000)
                .itemID(ItemName.HOP_DIEM)
                .gold(50)
                .expire(ConstTime.WEEK)
                .build());
        StoreManager.getInstance().addItem((byte) StoreManager.TYPE_FOOD, ItemStore.builder()
                .id(1017)
                .itemID(ItemName.GIAY_GOI_THUONG)
                .coin(50000)
                .expire(ConstTime.WEEK)
                .build());
    }

    @Override
    public void initMap(Zone zone) {
        boolean isTrungThu = NinjaUtils.isTrungThu();
        Map map = zone.map;
        int mapID = map.id;
        switch (mapID) {
            case MapName.TRUONG_OOKAZA:
                zone.addTree(Tree.builder().id(EffectAutoDataManager.CAY_TRUNG_THU).x((short) 1426).y((short) 552).build());
                zone.addTree(Tree.builder().id(EffectAutoDataManager.CAY_TRUNG_THU_2).x((short) 784).y((short) 648).build());
                zone.addNpc(NpcFactory.getInstance().newNpc(99, NpcName.LONG_DEN_2, 1626, 552, 0));
                break;
            case MapName.TRUONG_HARUNA:
                zone.addTree(Tree.builder().id(EffectAutoDataManager.CAY_TRUNG_THU).x((short) 502).y((short) 408).build());
                zone.addTree(Tree.builder().id(EffectAutoDataManager.CAY_TRUNG_THU).x((short) 1863).y((short) 360).build());
                zone.addTree(Tree.builder().id(EffectAutoDataManager.CAY_TRUNG_THU).x((short) 2048).y((short) 360).build());
                zone.addNpc(NpcFactory.getInstance().newNpc(99, NpcName.LONG_DEN_2, 702, 408, 0));
                break;
            case MapName.TRUONG_HIROSAKI:
                zone.addTree(Tree.builder().id(EffectAutoDataManager.CAY_TRUNG_THU).x((short) 1207).y((short) 168).build());
                zone.addNpc(NpcFactory.getInstance().newNpc(99, NpcName.LONG_DEN_2, 1407, 168, 0));
                break;
        }
    }

}
