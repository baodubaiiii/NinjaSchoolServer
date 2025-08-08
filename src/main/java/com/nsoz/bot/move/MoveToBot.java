package com.nsoz.bot.move;

import com.nsoz.map.TileMap;
import com.nsoz.map.zones.Zone;
import com.nsoz.mob.Mob;
import com.nsoz.model.Char;
import com.nsoz.util.NinjaUtils;
import lombok.Setter;
import com.nsoz.bot.IMove;

public class MoveToBot implements IMove {

    @Setter
    protected Object target;

    public MoveToBot(Object target) {
        this.target = target;
    }

    @Override
    public void move(Char owner) {
        if (target == null || owner.isDead || owner.isDontMove()) return;

        int targetX = 0, targetY = 0;
        if (target instanceof Char charTarget) {
            if (charTarget.isDead) return;
            targetX = charTarget.x;
            targetY = charTarget.y;
        } else if (target instanceof Mob mobTarget) {
            if (mobTarget.isDead) target = findNearbyMob(owner);
            if (target == null) return;
            targetX = mobTarget.x;
            targetY = mobTarget.y;
        }

        int distance = NinjaUtils.getDistance(owner.x, owner.y, targetX, targetY);
        if (distance < 100) return;

        Zone zone = owner.zone;
        owner.preX = owner.x;
        owner.preY = owner.y;
        
        int dir = targetX > owner.x ? 1 : -1;
        int moveDistance = NinjaUtils.nextInt(50, 90) * dir;
        owner.x = (short) Math.max(24, Math.min(owner.x + moveDistance, zone.tilemap.pxw - 24));

        if (owner.isCrossMap(owner.x, owner.y)) owner.x -= moveDistance * 2;

        short tempX = (short) (owner.x + 11);
        short tempY = (short) (owner.y - 16);

        if (zone.tilemap.isInWaypoint(tempX, tempY) || owner.isCrossMap(owner.x, owner.y)) {
            owner.x = owner.preX;
            owner.y = owner.preY;
        } else {
            owner.y -= 24;
            owner.y = zone.tilemap.collisionY(owner.x, owner.y);
            if (Math.abs(owner.x - targetX) < 100) owner.y = (short) (targetY < owner.y ? owner.y - 72 : targetY);
        }

        if (owner.clone != null && owner.clone.isNhanBan && !owner.clone.isDead) {
            owner.clone.move((short) (NinjaUtils.nextInt(-50, 50) + owner.x), owner.y);
        }

        zone.getService().playerMove(owner);
    }

    private Mob findNearbyMob(Char owner) {
        return owner.zone.monsters.stream().filter(mob -> !mob.isDead).findFirst().orElse(null);
    }
}
