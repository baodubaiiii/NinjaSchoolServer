package com.nsoz.event;

import com.nsoz.constants.CMDInputDialog;
import com.nsoz.constants.CMDMenu;
import com.nsoz.constants.ConstTime;
import com.nsoz.constants.ItemName;
import com.nsoz.constants.ItemOptionName;
import com.nsoz.constants.MapName;
import com.nsoz.constants.NpcName;
import com.nsoz.effect.Effect;
import com.nsoz.effect.EffectAutoDataManager;
import static com.nsoz.event.Event.useVipEventItem;
import com.nsoz.event.eventpoint.EventPoint;
import com.nsoz.item.Item;
import com.nsoz.item.ItemFactory;
import com.nsoz.lib.RandomCollection;
import com.nsoz.map.Map;
import com.nsoz.map.Tree;
import com.nsoz.map.zones.Zone;
import com.nsoz.model.Char;
import com.nsoz.model.InputDialog;
import com.nsoz.model.Menu;
import com.nsoz.network.Service;
import com.nsoz.option.ItemOption;
import com.nsoz.store.ItemStore;
import com.nsoz.store.StoreManager;
import com.nsoz.util.NinjaUtils;
import java.util.ArrayList;
import java.util.List;

public class OFF extends Event {
    public OFF() {
        setId(Event.OFF);
    }

    @Override
    public void initMap(Zone zone) {
        Map map = zone.map;
        int mapID = map.id;
        switch (mapID) {
            case MapName.TRUONG_OOKAZA:
                zone.addTree(Tree.builder().id(EffectAutoDataManager.CAY_HALLOWEEN).x((short) 1426).y((short) 552).build());
                zone.addTree(Tree.builder().id(EffectAutoDataManager.CAY_HALLOWEEN).x((short) 784).y((short) 648).build());
                break;

        }
    }


@Override
public void initStore() {
    System.out.println("Initializing store for OFF event.");
}


@Override
public void action(Char p, int type, int amount) {
        System.out.println("Initializing store for OFF event.");
}

    @Override
    public void menu(Char p) {
      //  p.menus.clear();
        p.menus.add(new Menu(CMDMenu.EXECUTE, "Nói chuyện", () -> {
            StringBuilder sb = new StringBuilder();
            //sb.append("THÔNG BÁO").append("\n");
            sb.append("Hiện tại chưa có sự kiện diễn ra, hãy chờ đón các sự kiện trong thời gian sắp tới nhé!").append("\n");
            p.getService().showAlert("THÔNG BÁO", sb.toString());
        }));

    }
}
