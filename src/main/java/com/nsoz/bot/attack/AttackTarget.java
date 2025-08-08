package com.nsoz.bot.attack;

import com.nsoz.model.Char;
import com.nsoz.skill.Skill;
import java.util.ArrayList;
import com.nsoz.bot.Bot;
import com.nsoz.bot.IAttack;
import com.nsoz.mob.Mob;


public class AttackTarget implements IAttack {

    private Object target; 

    public AttackTarget(Object target) {
        this.target = target;
    }

    @Override
    public void attack(Bot owner) {
        if (owner.isDead || (target instanceof Char && ((Char) target).isDead) || (target instanceof Mob && ((Mob) target).isDead)) {
            if (target instanceof Mob && ((Mob) target).isDead) {
                Mob newTarget = findAnyAliveMob(owner);
                if (newTarget != null) {
                    target = newTarget;
                } else {
                    return;
                }
            } else {
                return;
            }
        }

        if (owner.isDontAttack()) {
            return;
        }

        if (target instanceof Char) {
            Char playerTarget = (Char) target;
            attackPlayer(owner, playerTarget);
        } else if (target instanceof Mob) {
            Mob monsterTarget = (Mob) target;
            attackMonster(owner, monsterTarget);
        }
    }

    private void attackPlayer(Bot owner, Char playerTarget) {
        for (Skill skill : owner.vSkillFight) {
            if (!skill.isCooldown() && skill.template.type == Skill.SKILL_CLICK_USE_BUFF) {
                owner.useSkillBuff((byte) (playerTarget.x > owner.x ? 1 : -1), skill);
            }
        }
        owner.vSkillFight.sort((o1, o2) -> Integer.compare(o2.level, o1.level));
        for (Skill skill : owner.vSkillFight) {
            if (!skill.isCooldown() && skill.template.type == Skill.SKILL_CLICK_USE_ATTACK) {
                int num = (owner.classId == 0 || owner.classId == 1 || owner.classId == 3 || owner.classId == 5) ? 40 : 0;
                int num2 = owner.x - skill.dx;
                int num3 = owner.x + skill.dx;
                int num4 = owner.y - skill.dy - num;
                int num5 = owner.y + skill.dy;
                if (num2 <= playerTarget.x && playerTarget.x <= num3 && num4 <= playerTarget.y && playerTarget.y <= num5) {
                    owner.selectedSkill = skill;
                    break;
                }
            }
        }

        if (owner.isMeCanAttackOtherPlayer(playerTarget)) {
            ArrayList<Char> list = new ArrayList<>();
            list.add(playerTarget);
            owner.attackCharacter(list);
            if (owner.clone != null && owner.clone.isNhanBan && !owner.clone.isDead) {
                owner.clone.attackCharacter(list);
            }
        }
    }

    private void attackMonster(Bot owner, Mob monsterTarget) {
        for (Skill skill : owner.vSkillFight) {
            if (!skill.isCooldown() && skill.template.type == Skill.SKILL_CLICK_USE_BUFF) {
                owner.useSkillBuff((byte) (monsterTarget.x > owner.x ? 1 : -1), skill);
            }
        }
        owner.vSkillFight.sort((o1, o2) -> Integer.compare(o2.level, o1.level));
        for (Skill skill : owner.vSkillFight) {
            if (!skill.isCooldown() && skill.template.type == Skill.SKILL_CLICK_USE_ATTACK) {
                int num = (owner.classId == 0 || owner.classId == 1 || owner.classId == 3 || owner.classId == 5) ? 40 : 0;
                int num2 = owner.x - skill.dx;
                int num3 = owner.x + skill.dx;
                int num4 = owner.y - skill.dy - num;
                int num5 = owner.y + skill.dy;
                if (num2 <= monsterTarget.x && monsterTarget.x <= num3 && num4 <= monsterTarget.y && monsterTarget.y <= num5) {
                    owner.selectedSkill = skill;
                    break;
                }
            }
        }

        ArrayList<Mob> monsterList = new ArrayList<>();
        monsterList.add(monsterTarget);
        owner.attackMonster(monsterList);
    }

    private Mob findAnyAliveMob(Char owner) {
        for (Mob mob : owner.zone.monsters) {
            if (!mob.isDead) {
                return mob;
            }
        }
        return null;
    }
}
