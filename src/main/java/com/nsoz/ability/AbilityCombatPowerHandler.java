package com.nsoz.ability;

import com.nsoz.server.GameData;

/**
 *
 * @author dungb
 */
public class AbilityCombatPowerHandler {

    public static float GetPoint(int optionId, int param) {
        switch (optionId) {
            //            case 85://tinh luyen
            //                switch(param){
            //                    case 7:
            //                    case 8:
            //                    case 9:
            //                         return param * 0.8f;
            //                    case 5:
            //                    case 6:
            //                         return param * 0.7f;//cap 5,6 tang 0,6f
            //                    case 3:
            //                    case 4:
            //                        return  param * 0.6f;// cap 3,4 tang 0.6
            //                    default:
            //                        return param * 0.5f;//mac dinh tang 0.5f  max tinh luyen 9
            //                }
            default:
                if (optionId == 85) {
                    //System.out.print("opt: " + optionId +   " | " + GameData.getInstance().AbilityCombatPowerTemplates.get(optionId + "").coefficient * param);   
                }
                return GameData.getInstance().AbilityCombatPowerTemplates.get(optionId + "").coefficient * param;

        }
    }

    public static float GetPointUpgrade(int upgrade) {

        if (upgrade <= 0) {
            return 0;
        }

        // System.out.print("GetPointUpgrade: " + upgrade + " | " +   GameData.getInstance().AbilityCombatPowerUpgradeTemplates.get(upgrade + "") + "\n");
        return GameData.getInstance().AbilityCombatPowerUpgradeTemplates.get(upgrade + "").coefficient;

    }
}
