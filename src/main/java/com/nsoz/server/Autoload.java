package com.nsoz.server;

import com.nsoz.clan.Clan;
import com.nsoz.event.Event;
import com.nsoz.model.Char;
import static com.nsoz.server.NinjaSchool.saveClanAction;
import com.nsoz.stall.StallManager;
import com.nsoz.util.Log;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 *
 * @author ADMIN
 */
public class Autoload {

    private static final long INITIAL_DELAY = 0;
    private static final long PERIOD = 1 * 60 * 1000; // 1 minute
//    private static final long PERIOD = 5 * 1000; // 5 giây

    public static void start() {
        Autoload autoload = new Autoload();
        autoload.startAutoload();
    }

    public void startAutoload() {
        ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor();
        executorService.scheduleAtFixedRate(this::autoSave, INITIAL_DELAY, PERIOD, TimeUnit.MILLISECONDS);
    }

    private void autoSave() {
        if (Server.start) {
            Server.saveAll();
            NinjaSchool.refreshTopAction();
            //Log.info("Đã Lưu Dữ Liệu Server");
        } else {
            Log.info("Máy chủ chưa bật");
        }
    }
}
