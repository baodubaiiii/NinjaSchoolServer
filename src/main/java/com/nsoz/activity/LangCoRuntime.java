package com.nsoz.activity;

import com.nsoz.server.SpawnBoss;
import com.nsoz.server.SpawnBossManager;
import java.time.LocalTime;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 */
public class LangCoRuntime {

    private static final int CHECK_INTERVAL = 1; // Kiểm tra mỗi 1 phút
    private static final TimeUnit TIME_UNIT = TimeUnit.MINUTES;

    private static final LocalTime START_TIME = LocalTime.of(21, 55);
    private static final LocalTime END_TIME = LocalTime.of(23, 0);

    private static volatile boolean isActive = false;

    private static final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    public static void start() {
        scheduler.scheduleAtFixedRate(LangCoRuntime::checkAndUpdateStatus, 0, CHECK_INTERVAL, TIME_UNIT);
        System.out.println("[LangCoRuntime] started! Kiểm tra mỗi " + CHECK_INTERVAL + " phút.");
    }
    private static void InitAllBoss(){
        var LangCoBosses = SpawnBossManager.getInstance().getListSpawnBoss(SpawnBossManager.LANG_CO);
        
        for(SpawnBoss sp : LangCoBosses){
            sp.spawn();
        }
        System.out.println("[LangCoRuntime] Init toàn bộ boss");

        
    }
    private static void checkAndUpdateStatus() {
        LocalTime now = LocalTime.now();

        if (!isActive && !now.isBefore(START_TIME) && now.isBefore(END_TIME)) {
            isActive = true;
            InitAllBoss();
            System.out.println("[LangCoRuntime] Hoạt Động Làng Cổ đã BẬT lúc " + now);
        } else if (isActive && !now.isBefore(END_TIME)) {
            isActive = false;
            System.out.println("[LangCoRuntime] Hoạt Động Làng Cổ đã TẮT lúc " + now);
        }
    }

    public static boolean isActive() {
        return isActive;
    }

    public static void shutdown() {
        scheduler.shutdownNow();
        System.out.println("[LangCoRuntime] Auto control đã dừng.");
    }
}
