package com.nsoz.model;

import com.nsoz.server.*;
import com.nsoz.constants.CMDMenu;
import com.nsoz.constants.ItemOptionName;
import com.nsoz.item.Item;
import com.nsoz.item.ItemFactory;
import com.nsoz.item.ItemManager;
import com.nsoz.model.Char;
import com.nsoz.model.Menu;
import com.nsoz.option.ItemOption;
import com.nsoz.util.NinjaUtils;
import java.util.ArrayList;
import java.util.HashMap;

/**
 *
 * @author KSPR
 */
public class SelectOptionItem {

    public static HashMap<Integer, Integer> option_select = new HashMap<>();

    private static void initOption() {
        option_select.put(ItemOptionName.CONG_THEM_TIEM_NANG_ADD_POINT_PERCENT_TYPE_0, NinjaUtils.nextInt(25, 30));
        option_select.put(ItemOptionName.HP_TOI_DA_ADD_POINT_TYPE_1, NinjaUtils.nextInt(4000, 5000));
        option_select.put(ItemOptionName.MP_TOI_DA_ADD_POINT_TYPE_1, 5000);
        option_select.put(ItemOptionName.NE_DON_ADD_POINT_TYPE_8, 150);
        option_select.put(ItemOptionName.CHINH_XAC_ADD_POINT_TYPE_8, 150);
        option_select.put(ItemOptionName.TAN_CONG_ADD_POINT_TYPE_8, 2000);
        option_select.put(ItemOptionName.CHI_MANG_ADD_POINT_TYPE_8, 100);
        option_select.put(ItemOptionName.TAN_CONG_ADD_POINT_PERCENT_TYPE_8, 20);
        option_select.put(ItemOptionName.KHANG_HOA_ADD_POINT_TYPE_1, 300);
        option_select.put(ItemOptionName.KHANG_PHONG_ADD_POINT_TYPE_1, 300);
        option_select.put(ItemOptionName.KHANG_BANG_ADD_POINT_TYPE_1, 300);
    }

    public static void doMenuSelectItemOption(Char c) {
        ArrayList<Integer> op = new ArrayList<>();
        ArrayList<ItemOption> itemOptions = new ArrayList<>();
        c.menus.clear();
        for (int optionId : SelectOptionItem.option_select.keySet()) {
            if (!op.contains(optionId)) {
                c.menus.add(new Menu(CMDMenu.EXECUTE, ItemManager.getInstance().getItemOptionTemplate(optionId).name, () -> {
                    op.add(optionId);
                    itemOptions.add(new ItemOption(optionId, SelectOptionItem.option_select.get(optionId)));
                    c.menus.clear();
                    for (int optionId_2 : SelectOptionItem.option_select.keySet()) {
                        if (!op.contains(optionId_2)) {
                            c.menus.add(new Menu(CMDMenu.EXECUTE, ItemManager.getInstance().getItemOptionTemplate(optionId_2).name, () -> {
                                op.add(optionId_2);
                                itemOptions.add(new ItemOption(optionId_2, SelectOptionItem.option_select.get(optionId_2)));
                                ArrayList<ItemOption> ops = new ArrayList<>();
                                for (int opid : option_select.keySet()) {
                                    if (!op.contains(opid)) {
                                        ops.add(new ItemOption(opid, option_select.get(opid)));
                                    }
                                }
                                while (itemOptions.size() < 7) {
                                    ItemOption itemOption = ops.remove(NinjaUtils.nextInt(ops.size()));
                                    itemOptions.add(new ItemOption(itemOption.optionTemplate.id, NinjaUtils.nextInt((itemOption.param / 100 * 80), itemOption.param)));
                                }
                                doMenuSelectItem(c, itemOptions);
                            }));
                        }
                    }
                    c.getService().openUIMenu();
                }));
            }
        }
        c.getService().openUIMenu();
    }

    private static void doMenuSelectItem(Char c, ArrayList<ItemOption> op) {
        Item[] ims = new Item[]{ItemFactory.getInstance().newItem(816), ItemFactory.getInstance().newItem(817)};
        c.menus.clear();
        for (Item im : ims) {
            c.menus.add(new Menu(CMDMenu.EXECUTE, im.template.name, () -> {
                im.yen = 0;
                im.upgrade = 0;
                for (int i = 0; i < op.size(); i++) {
                    im.options.add(op.get(i));
                }
                c.addItemToBag(im);
                c.rewardTop_Event(c, 1);
            }));
        }
        c.getService().openUIMenu();
    }

    static {
        initOption();
    }

}
