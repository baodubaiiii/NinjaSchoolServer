/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.nsoz.bot.move;

import com.nsoz.bot.IMove;
import com.nsoz.map.TileMap;
import com.nsoz.map.zones.Zone;
import com.nsoz.model.Char;
import com.nsoz.util.NinjaUtils;

/**
 *
 * @author kitakeyos - Hoàng Hữu Dũng
 */
public class botMovefull implements IMove {

    @Override
    public void move(Char owner) {
        if (owner.isDead) {
            return;
        }
        if (owner.isDontMove()) {
            return;
        }

        Zone zone = owner.zone;
        short preX = owner.x;
        short preY = owner.y;
        int dir = (NinjaUtils.nextBoolean() ? -1 : 1);
        int x = NinjaUtils.nextInt(50, 200) * dir;
        int y = NinjaUtils.nextInt(10, 200) * (NinjaUtils.nextBoolean() ? -1 : 1);

        short newX = (short) (preX + x);
        short newY = (short) (preY + y);
        if (newX < 24) {
            newX = 24;
        }
        if (newX > zone.tilemap.pxw - 24) {
            newX = (short) (zone.tilemap.pxw - 24);
        }
        if (newY < 24) {
            newY = 24;
        }
        if (newY > zone.tilemap.pxh - 24) {
            newY = (short) (zone.tilemap.pxh - 24);
        }
        newY = zone.tilemap.collisionY(newX, newY);
        boolean isJump = NinjaUtils.nextInt(5) == 0;
        if (isJump) {
            newY -= 72; // Nhảy cao hơn khi va chạm
        }
        if (owner.isCrossMap(newX, newY)) {
            newX = preX;
            newY = preY;
        }
        owner.zone.move(owner, newX, newY);
    }
}
