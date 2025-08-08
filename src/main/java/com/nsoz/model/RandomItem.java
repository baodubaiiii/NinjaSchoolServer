package com.nsoz.model;

import com.nsoz.constants.ItemName;
import com.nsoz.db.jdbc.DbManager;
import com.nsoz.event.Event;
import com.nsoz.item.ItemManager;
import com.nsoz.item.ItemTemplate;
import com.nsoz.lib.RandomCollection;
import com.nsoz.server.LeakAwareConnection;
import com.nsoz.util.Log;
import com.nsoz.util.StringUtils;
import java.util.HashMap;
import java.util.Map;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.attribute.BasicFileAttributes;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

public class RandomItem {

    public static int[] DONG_XU = {50, 30, 20, 10, 10};

    public static final RandomCollection<Integer> KHI_BAO = new RandomCollection<>();
    public static final RandomCollection<Integer> LANG_BAO = new RandomCollection<>();
    public static final RandomCollection<Integer> RUONG_MAY_MAN_2 = new RandomCollection<>();
    public static final RandomCollection<Integer> BANH_KHUC_CAY_CHOCOLATE = new RandomCollection<>();
    public static final RandomCollection<Integer> BANH_KHUC_CAY_DAU_TAY = new RandomCollection<>();
    public static final RandomCollection<Integer> VUA_TUAN_LOC = new RandomCollection<>();
    public static final RandomCollection<Integer> DOI_DIEM_NGUOI_TUYET_XU = new RandomCollection<>();
    public static final RandomCollection<Integer> DOI_DIEM_NGUOI_TUYET_LUONG = new RandomCollection<>();
    public static final RandomCollection<Integer> QUA_TRANG_TRI = new RandomCollection<>();
    public static final RandomCollection<Integer> HOP_QUA_TRANG_TRI = new RandomCollection<>();
    public static final RandomCollection<Integer> BOSS_VDMQ = new RandomCollection<>();
    public static final RandomCollection<Integer> BOSS = new RandomCollection<>();
    public static final RandomCollection<Integer> BOSS_EVENT = new RandomCollection<>();
    public static final RandomCollection<Integer> TRUNG_THU = new RandomCollection<>();
    public static final RandomCollection<Integer> NOEL = new RandomCollection<>();
    public static final RandomCollection<Integer> ITEM = new RandomCollection<>();
    public static final RandomCollection<Integer> LANG_CO = new RandomCollection<>();
    public static final RandomCollection<Integer> BOSS_LANG_CO = new RandomCollection<>();
    public static final RandomCollection<Integer> UPYEN = new RandomCollection<>();
    public static final RandomCollection<Integer> UPluong = new RandomCollection<>();
    public static final RandomCollection<Integer> vt = new RandomCollection<>();
    public static final RandomCollection<Integer> LANG_TRUYEN_THUYET = new RandomCollection<>();
    public static final RandomCollection<Integer> VDMQ = new RandomCollection<>();
    public static final RandomCollection<Integer> LAT_HINH = new RandomCollection<>();
    public static final RandomCollection<Integer> SACH_VO_CONG_120 = new RandomCollection<>();
    public static final RandomCollection<Integer> BOSS_LANG_TRUYEN_THUYET = new RandomCollection<>();
    public static final RandomCollection<Integer> RUONG_CHIEN_TRUONG = new RandomCollection<>();
    public static final RandomCollection<Integer> TET = new RandomCollection<>();
    public static final RandomCollection<Integer> BANH_CHUNG = new RandomCollection<>();
    public static final RandomCollection<Integer> BANH_TET = new RandomCollection<>();
    public static final RandomCollection<Integer> BUA_MAY_MAN = new RandomCollection<>();
    public static final RandomCollection<Integer> THAN_TAI = new RandomCollection<>();
    public static final RandomCollection<Integer> WOMAN_DAY = new RandomCollection<>();
    public static final RandomCollection<Integer> HUNG_KING = new RandomCollection<>();
    public static final RandomCollection<Integer> SEA_GAME = new RandomCollection<>();
    public static final RandomCollection<Integer> TRE_XANH_TRAM_DOT = new RandomCollection<>();
    public static final RandomCollection<Integer> TRE_VANG_TRAM_DOT = new RandomCollection<>();
    public static final RandomCollection<Integer> THANH_VAT = new RandomCollection<>();
    public static final RandomCollection<Integer> CUP_VANG = new RandomCollection<>();
    public static final RandomCollection<Integer> LINH_VAT = new RandomCollection<>();
    public static final RandomCollection<Integer> BOSS_LDGT = new RandomCollection<>();
    public static final RandomCollection<Integer> LANH_DIA_GIA_TOC = new RandomCollection<>();
    public static final RandomCollection<Integer> SUMMER = new RandomCollection<>();
    public static final RandomCollection<Integer> NUOC_DIET_KHUAN = new RandomCollection<>();
    public static final RandomCollection<Integer> THAT_THU_BAO = new RandomCollection<>();
    public static final RandomCollection<Integer> RUONG_HAC_AM = new RandomCollection<>();
    public static final RandomCollection<Integer> LONG_DEN = new RandomCollection<>();
    public static final RandomCollection<Integer> HOP_BANH_THUONG = new RandomCollection<>();
    public static final RandomCollection<Integer> HOP_BANH_THUONG_HANG = new RandomCollection<>();
    public static final RandomCollection<Integer> RUONG_NGOC = new RandomCollection<>();
    public static final RandomCollection<Integer> DIEU_VAI = new RandomCollection<>();
    public static final RandomCollection<Integer> TUI_QUA_NOEL = new RandomCollection<>();
    public static final RandomCollection<Integer> DIEU_GIAY = new RandomCollection<>();
    public static final RandomCollection<Integer> Halloween = new RandomCollection<>();
    public static final RandomCollection<Integer> HOP_MA_QUY = new RandomCollection<>();
    public static final RandomCollection<Integer> KEO_TAO = new RandomCollection<>();
    public static final RandomCollection<Integer> HANG_VI_THU = new RandomCollection<>();
        
    public static void updateRandomItemData() {
        PreparedStatement stmt = null;
        ResultSet resultSet = null;
        try (Connection conn = LeakAwareConnection.wrap(DbManager.getConnection())) {
            String query = "SELECT `name_event`, `name_data`, `data` FROM `item_roi`";
            stmt = conn.prepareStatement(query);
            resultSet = stmt.executeQuery();
            while (resultSet.next()) {
                String name_event = resultSet.getString("name_event");
                String name_data = resultSet.getString("name_data");
                String data = resultSet.getString("data");
                if (name_data == null || data == null) {
                    continue;
                }
                clear(name_data);
                
                JSONArray jsonArr = (JSONArray) JSONValue.parse(data);
                for (int i = 0; i < jsonArr.size(); i++) {
                    JSONObject jsonObj = (JSONObject) JSONValue.parse(jsonArr.get(i).toString());
                    double percent = Double.parseDouble(jsonObj.get("percent").toString());
                    int id = Integer.parseInt(jsonObj.get("id").toString());
                    switch (name_data) {
                        case "Halloween":
                            Halloween.add(percent, id);
                            break;
                        case "RUONG_NGOC":
                            RUONG_NGOC.add(percent, id);
                            break;
                        case "SUMMER":
                            SUMMER.add(percent, id);
                            break;
                        case "DIEU_VAI":
                            DIEU_VAI.add(percent, id);
                            break;
                        case "DIEU_GIAY":
                            DIEU_GIAY.add(percent, id);
                            break;
                        case "BOSS_LANG_TRUYEN_THUYET":
                            BOSS_LANG_TRUYEN_THUYET.add(percent, id);
                            break;
                        case "LANG_TRUYEN_THUYET":
                            LANG_TRUYEN_THUYET.add(percent, id);
                            break;
                        case "BOSS_LANG_CO":
                            BOSS_LANG_CO.add(percent, id);
                            break;
                        case "LANG_CO":
                            LANG_CO.add(percent, id);
                            break;
                        case "NOEL":
                            NOEL.add(percent, id);
                            break;
                        case "BANH_KHUC_CAY_CHOCOLATE":
                            BANH_KHUC_CAY_CHOCOLATE.add(percent, id);
                            break;
                        case "BANH_KHUC_CAY_DAU_TAY":
                            BANH_KHUC_CAY_DAU_TAY.add(percent, id);
                            break;
                        case "MAP":
                            ITEM.add(percent, id);
                            break;
                        case "BOSS":
                            BOSS.add(percent, id);
                            break;
                        case "BOSS_EVENT":
                            BOSS_EVENT.add(percent, id);
                            break;
                        case "UPYEN":
                            UPYEN.add(percent, id);
                            break;
                        case "UPluong":
                            UPluong.add(percent, id);
                            break;
                        case "MAP_VITHU":
                            vt.add(percent, id);
                            break;
                        case "TET":
                            TET.add(percent, id);
                            break;
                        case "BANH_CHUNG":
                            BANH_CHUNG.add(percent, id);
                            break;
                        case "BANH_TET":
                            BANH_TET.add(percent, id);
                            break;
                        case "TRUNG_THU":
                            TRUNG_THU.add(percent, id);
                            break;
                        case "HOP_BANH_THUONG":
                            HOP_BANH_THUONG.add(percent, id);
                            break;
                        case "HOP_BANH_THUONG_HANG":
                            HOP_BANH_THUONG_HANG.add(percent, id);
                            break;
                        case "VDMQ":
                            VDMQ.add(percent, id);
                            break;
                        case "BOSS_VDMQ":
                            BOSS_VDMQ.add(percent, id);
                            break;
                        case "KHI_BAO":
                            KHI_BAO.add(percent, id);
                            break;
                        case "LANG_BAO":
                            LANG_BAO.add(percent, id);
                            break;
                        case "TUI_NGOC":
                            TUI_QUA_NOEL.add(percent, id);
                            break;
                        case "VUA_TUAN_LOC":
                            VUA_TUAN_LOC.add(percent, id);
                            break;
                        case "DOI_DIEM_NGUOI_TUYET_XU":
                            DOI_DIEM_NGUOI_TUYET_XU.add(percent, id);
                            break;
                        case "DOI_DIEM_NGUOI_TUYET_LUONG":
                            DOI_DIEM_NGUOI_TUYET_LUONG.add(percent, id);
                            break;
                        case "HOP_QUA_TRANG_TRI":
                            HOP_QUA_TRANG_TRI.add(percent, id);
                            break;
                        case "QUA_TRANG_TRI":
                            QUA_TRANG_TRI.add(percent, id);
                            break;
                        case "SACH_VO_CONG_120":
                            SACH_VO_CONG_120.add(percent, id);
                            break;
                        case "RUONG_CHIEN_TRUONG":
                            RUONG_CHIEN_TRUONG.add(percent, id);
                            break;
                        case "RUONG_HAC_AM":
                            RUONG_HAC_AM.add(percent, id);
                            break;
                        case "BUA_MAY_MAN":
                            BUA_MAY_MAN.add(percent, id);
                            break;
                        case "LINH_VAT":
                            LINH_VAT.add(percent, id);
                            break;
                        case "THAT_THU_BAO":
                            THAT_THU_BAO.add(percent, id);
                            break;
                        case "HANG_VI_THU":
                            HANG_VI_THU.add(percent, id);
                            break;
                        case "LONG_DEN":
                            LONG_DEN.add(percent, id);
                            break;
                        case "HOP_MA_QUY":
                            HOP_MA_QUY.add(percent, id);
                            break;
                        case "KEO_TAO":
                            KEO_TAO.add(percent, id);
                            break;
                        case "BOSS_LDGT":
                            BOSS_LDGT.add(percent, id);
                            break;
                        case "LDGT":
                            LANH_DIA_GIA_TOC.add(percent, id);
                            break;
                        default:
                            Log.warn("Không tìm thấy random collection cho name_data: " + name_data);
                            break;
                    }
                }
            }
            Log.info("Load Item Roi Thanh Cong");
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (resultSet != null) resultSet.close();
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static void clear(String type) {
        switch (type) {
            case "RUONG_NGOC" ->
                    RUONG_NGOC.clearMap();
            case "SUMMER" ->
                    SUMMER.clearMap();
            case "DIEU_VAI" ->
                    DIEU_VAI.clearMap();
            case "DIEU_GIAY" ->
                    DIEU_GIAY.clearMap();
            case "BOSS_LANG_TRUYEN_THUYET" ->
                    BOSS_LANG_TRUYEN_THUYET.clearMap();
            case "LANG_TRUYEN_THUYET" ->
                    LANG_TRUYEN_THUYET.clearMap();
            case "BOSS_LANG_CO" ->
                    BOSS_LANG_CO.clearMap();
            case "LANG_CO" ->
                    LANG_CO.clearMap();
            case "NOEL" ->
                    NOEL.clearMap();
            case "BANH_KHUC_CAY_CHOCOLATE" ->
                    BANH_KHUC_CAY_CHOCOLATE.clearMap();
            case "BANH_KHUC_CAY_DAU_TAY" ->
                    BANH_KHUC_CAY_DAU_TAY.clearMap();
            case "MAP" ->
                    ITEM.clearMap();
            case "BOSS" ->
                    BOSS.clearMap();
            case "BOSS_EVENT" ->
                    BOSS_EVENT.clearMap();
            case "UPYEN" ->
                    UPYEN.clearMap();
            case "UPluong" ->
                    UPluong.clearMap();
            case "MAP_VITHU" ->
                    vt.clearMap();
            case "TET" ->
                    TET.clearMap();
            case "BANH_CHUNG" ->
                    BANH_CHUNG.clearMap();
            case "BANH_TET" ->
                    BANH_TET.clearMap();
            case "TRUNG_THU" ->
                    TRUNG_THU.clearMap();
            case "HOP_BANH_THUONG" ->
                    HOP_BANH_THUONG.clearMap();
            case "HOP_BANH_THUONG_HANG" ->
                    HOP_BANH_THUONG_HANG.clearMap();
            case "VDMQ" ->
                    VDMQ.clearMap();
            case "BOSS_VDMQ" ->
                    BOSS_VDMQ.clearMap();
            case "KHI_BAO" ->
                    KHI_BAO.clearMap();
            case "LANG_BAO" ->
                    LANG_BAO.clearMap();
            case "TUI_NGOC" ->
                    TUI_QUA_NOEL.clearMap();
            case "VUA_TUAN_LOC" ->
                    VUA_TUAN_LOC.clearMap();
            case "DOI_DIEM_NGUOI_TUYET_XU" ->
                    DOI_DIEM_NGUOI_TUYET_XU.clearMap();
            case "DOI_DIEM_NGUOI_TUYET_LUONG" ->
                    DOI_DIEM_NGUOI_TUYET_LUONG.clearMap();
            case "HOP_QUA_TRANG_TRI" ->
                    HOP_QUA_TRANG_TRI.clearMap();
            case "QUA_TRANG_TRI" ->
                    QUA_TRANG_TRI.clearMap();
            case "SACH_VO_CONG_120" ->
                    SACH_VO_CONG_120.clearMap();
            case "RUONG_CHIEN_TRUONG" ->
                    RUONG_CHIEN_TRUONG.clearMap();
            case "RUONG_HAC_AM" ->
                    RUONG_HAC_AM.clearMap();
            case "BUA_MAY_MAN" ->
                    BUA_MAY_MAN.clearMap();
            case "LINH_VAT" ->
                    LINH_VAT.clearMap();
            case "THAT_THU_BAO" ->
                    THAT_THU_BAO.clearMap();
            case "HANG_VI_THU" ->
                    HANG_VI_THU.clearMap();
            case "LONG_DEN" ->
                    LONG_DEN.clearMap();
            case "Halloween" ->
                    Halloween.clearMap();
            case "HOP_MA_QUY" ->
                    HOP_MA_QUY.clearMap();
            case "KEO_TAO" ->
                    KEO_TAO.clearMap();
            case "BOSS_LDGT" ->
                    BOSS_LDGT.clearMap();
            case "LDGT" ->
                    LANH_DIA_GIA_TOC.clearMap();
        }
    }

}
