package com.nsoz.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PlusPoint {
    private double resist;
    private double exact;
    private double hp_mp;
    private double reduce_damage;
    private double miss;
    private double dame;

    public PlusPoint() {
    }

    public PlusPoint(double resist, double exact, double hp_mp, double reduce_damage, double miss, double dame) {
        this.resist = resist;
        this.exact = exact;
        this.hp_mp = hp_mp;
        this.reduce_damage = reduce_damage;
        this.miss = miss;
        this.dame = dame;
    }

    public void addResist(double a) {
        this.resist += a;
    }

    public void addExact(double a) {
        this.exact += a;
    }

    public void addHpMp(double a) {
        this.hp_mp += a;
    }

    public void addRDame(double a) {
        this.reduce_damage += a;
    }

    public void addMiss(double a) {
        this.miss += a;
    }

    public void addDame(double a) {
        this.dame += a;
    }

    public String toString() {
        String str = "Thẻ ốc sên: %s (+ %s kháng tất cả)\n" +
                "Thẻ cóc xanh: %s (+ %s chính xác)\n" +
                "Thẻ nhím đá: %s (+ %s Hp,Mp)\n" +
                "Thẻ thỏ xám: %s (+ %s giảm ST)\n" +
                "Thẻ rùa vàng: %s (+ %s né đòn)\n" +
                "Thẻ nhện đốm: %s (+ %s tấn công)\n";

        str = String.format(str, (int)getResist(), (int)getResist(),  (int)getExact(),  (int)getExact(),  (int)getHp_mp(),  (int)(getHp_mp() * 5)
                ,  (int)getReduce_damage(),  (int)getReduce_damage(),  (int)getMiss(),  (int)getMiss(),  (int)getDame(),  (int)(getDame() * 5));

        return str;
    }
}
