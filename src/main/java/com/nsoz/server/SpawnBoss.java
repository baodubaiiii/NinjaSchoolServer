package com.nsoz.server;

import com.nsoz.lib.RandomCollection;
import com.nsoz.map.Map;
import com.nsoz.map.zones.Zone;
import com.nsoz.mob.Mob;
import com.nsoz.mob.MobManager;
import com.nsoz.mob.MobTemplate;
import com.nsoz.util.Log;
import com.nsoz.util.NinjaUtils;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class SpawnBoss {

    private int id;
    private Map map;
    private final RandomCollection<Integer> mobs = new RandomCollection<>();
    private Mob currMonster;
    private short x, y;
    private Zone spawnZone;
    private int zoneId;
    public SpawnBoss(int id, Map map, short x, short y) {
        this.id = id;
        this.map = map;
        this.x = x;
        this.y = y;
        zoneId = -1;
    }
public SpawnBoss(int id, Map map, short x, short y, int zoneDefaultId) {
        this.id = id;
        this.map = map;
        this.x = x;
        this.y = y;
        zoneId = zoneDefaultId;
    }
    public void add(int rate, int mobID) {
        mobs.add(rate, mobID);
    }
    
    public void updateBossStatus() {
        if (currMonster == null || currMonster.isDead) {
            if (spawnZone != null && SpawnBossManager.currentBosses.containsKey(spawnZone.tilemap.name)) {
                SpawnBossManager.currentBosses.remove(spawnZone.tilemap.name);
//                Log.debug("Boss tại khu " + spawnZone.tilemap.name + " đã bị tiêu diệt, xóa khỏi danh sách.");
            }
        }
    }

    public void spawn() {
        if (currMonster != null) {
            currMonster.die();
            currMonster = null;
        }
        // Luôn spawn boss tại zone có id = 0
//        Zone z = map.getZoneById(0);
//        this.spawnZone = z;
//        int mobID = mobs.next();
        if (zoneId == -1){
        zoneId = NinjaUtils.nextInt(map.getZones().size());
        }
        Zone z = map.getZoneById(zoneId);
        int mobID = mobs.next();
        
        MobTemplate mobTemplate = MobManager.getInstance().find(mobID);
        Mob mob = z.getMobFactory().createBoss((short) mobTemplate.getId(), mobTemplate.getHp(), mobTemplate.getLevel(), x, y);
        z.addMob(mob);
        currMonster = mob;

        SpawnBossManager.currentBosses.put(z.tilemap.name, mob);

        String text = mob.template.name + " đã xuất hiện ở " + z.tilemap.name + " khu " + z.id;
        GlobalService.getInstance().chat("Hệ thống", text);
        Log.debug(text + " khu " + z.id);
    }

}
