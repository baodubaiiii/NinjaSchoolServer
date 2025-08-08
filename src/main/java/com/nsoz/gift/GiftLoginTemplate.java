/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.nsoz.gift;

import com.nsoz.item.Item;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Huynh Gia Computer
 */
public class GiftLoginTemplate {
    private int id;
    private int day;
    private int luong;
    private int xu;
    private int yen;
    private ArrayList<Item> giftName;
public GiftLoginTemplate() {
        
    }
    public GiftLoginTemplate(int id, int day, int luong, int xu, int yen, ArrayList<Item> giftName) {
        this.id = id;
        this.day = day;
        this.luong = luong;
        this.xu = xu;
        this.yen = yen;
        this.giftName = giftName;
    }
}
