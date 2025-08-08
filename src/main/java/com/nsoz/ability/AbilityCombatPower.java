package com.nsoz.ability;

import com.nsoz.item.Equip;
import com.nsoz.item.Item;
import com.nsoz.item.Mount;
import com.nsoz.model.Char;
import com.nsoz.option.ItemOption;
import com.nsoz.server.GameData;

/**
 *
 * @author Admin
 */
public class AbilityCombatPower {

    public int GetAbilityCombatPower(Mount equip) {
        equip.diemToanNang = 0;
        if (!equip.isExpired()) {
            for (ItemOption o : equip.getOptions()) {
                int optionID = o.optionTemplate.id;

                equip.diemToanNang += AbilityCombatPowerHandler.GetPoint(optionID, o.param);

            }
            equip.diemToanNang += AbilityCombatPowerHandler.GetPointUpgrade(equip.upgrade);
        }
        return equip.diemToanNang;
    }

    public int GetAbilityCombatPower(Item equip) {
        equip.diemToanNang = 0;
        if (!equip.isExpired()) {
            for (ItemOption o : equip.getOptions()) {
                int optionID = o.optionTemplate.id;

                equip.diemToanNang += AbilityCombatPowerHandler.GetPoint(optionID, o.param);

            }
            equip.diemToanNang += AbilityCombatPowerHandler.GetPointUpgrade(equip.upgrade);

        }
        return equip.diemToanNang;
    }

    public int GetAbilityCombatPower(Equip equip) {
        equip.diemToanNang = 0;
        if (!equip.isExpired()) {
            for (ItemOption o : equip.getOptions()) {
                int optionID = o.optionTemplate.id;
                if (o.optionTemplate.type >= 3 && o.optionTemplate.type <= 7) {
                    if ((o.optionTemplate.type == 3 && equip.upgrade >= 4)
                            || (o.optionTemplate.type == 4 && equip.upgrade >= 8)
                            || (o.optionTemplate.type == 5 && equip.upgrade >= 12)
                            || (o.optionTemplate.type == 6 && equip.upgrade >= 14)
                            || (o.optionTemplate.type == 7 && equip.upgrade >= 16)) {
                        equip.diemToanNang += AbilityCombatPowerHandler.GetPoint(optionID, o.param);
                    }
                } else {
                    equip.diemToanNang += AbilityCombatPowerHandler.GetPoint(optionID, o.param);

                }
            }
            equip.diemToanNang += AbilityCombatPowerHandler.GetPointUpgrade(equip.upgrade);

        }
        return equip.diemToanNang;
    }
}
