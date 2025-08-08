package com.nsoz.bot.move;

import com.nsoz.map.TileMap;
import com.nsoz.map.zones.Zone;
import com.nsoz.mob.Mob;
import com.nsoz.model.Char;
import com.nsoz.util.NinjaUtils;
import lombok.Setter;
import com.nsoz.bot.IMove;

public class MoveToTarget implements IMove {

    @Setter
    protected Object target;

    public MoveToTarget(Object target) {
        this.target = target;
    }

    @Override
    public void move(Char owner) {
        if (target == null) {
            return;
        }

        if (owner.isDead || (target instanceof Char && ((Char) target).isDead) || (target instanceof Mob && ((Mob) target).isDead)) {
            if (target instanceof Mob && ((Mob) target).isDead) {
                Mob newTarget = findNearbyMob(owner);
                if (newTarget != null) {
                    target = newTarget;
                } else {
                    return;
                }
            } else {
                return;
            }
        }

        if (owner.isDontMove()) {
            return;
        }

        int targetX = 0, targetY = 0;
        if (target instanceof Char) {
            Char targetChar = (Char) target;
            targetX = targetChar.x;
            targetY = targetChar.y;
        } else if (target instanceof Mob) {
            Mob targetMob = (Mob) target;
            targetX = targetMob.x;
            targetY = targetMob.y;
        }

        int distance = NinjaUtils.getDistance(owner.x, owner.y, targetX, targetY);

        if (distance < 100) {
            return;
        }

        Zone zone = owner.zone;
        owner.preX = owner.x;
        owner.preY = owner.y;

        int dir = targetX > owner.x ? 1 : -1;
        int moveDistance = NinjaUtils.nextInt(50, 90) * dir;
        owner.x += moveDistance;

        if (owner.x < 24) owner.x = 24;
        if (owner.x > owner.zone.tilemap.pxw - 24) owner.x = (short) (owner.zone.tilemap.pxw - 24);

        if (owner.isCrossMap(owner.x, owner.y)) {
            owner.x -= moveDistance * 2;
        }

        short tempX = (short) (owner.x + 11);
        short tempY = (short) (owner.y - 16);
        if (zone.tilemap.isInWaypoint(tempX, tempY)) {
            owner.x = owner.preX;
            owner.y = owner.preY;
        }

        owner.y -= 24;
        owner.y = owner.zone.tilemap.collisionY(owner.x, owner.y);

        if (Math.abs(owner.x - targetX) < 100) {
            owner.y = (short) (targetY < owner.y ? owner.y - 72 : (short) targetY);
        }

        if (!owner.zone.tilemap.tileTypeAt(tempX, tempY, TileMap.T_TOP)) {
            owner.y = owner.zone.tilemap.collisionY(owner.x, owner.y);
        }

        if (owner.isCrossMap(owner.x, owner.y)) {
            owner.x = owner.preX;
            owner.y = owner.preY;
        }

        if (owner.clone != null && owner.clone.isNhanBan && !owner.clone.isDead) {
            owner.clone.move((short) (NinjaUtils.nextInt(-50, 50) + owner.x), owner.y);
        }

        owner.zone.getService().playerMove(owner);
    }

    private Mob findNearbyMob(Char owner) {
        for (Mob mob : owner.zone.monsters) {
            if (!mob.isDead) {
                return mob;
            }
        }
        return null;
    }
}
