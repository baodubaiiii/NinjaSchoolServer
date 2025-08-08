package com.nsoz.model;

import com.nsoz.ability.AbilityCustom;
import com.nsoz.bot.Bot;
import com.nsoz.bot.IAttack;
import com.nsoz.bot.IMove;
import com.nsoz.bot.attack.AttackAround;
import com.nsoz.bot.move.MoveToTarget;
import com.nsoz.bot.move.botMovefull;
import com.nsoz.constants.MapName;
import com.nsoz.constants.SkillName;
import com.nsoz.convert.Converter;
import com.nsoz.effect.EffectManager;
import com.nsoz.event.eventpoint.EventPoint;
import com.nsoz.fashion.FashionCustom;
import com.nsoz.item.*;
import com.nsoz.map.Map;
import com.nsoz.map.MapManager;
import com.nsoz.map.world.World;
import com.nsoz.map.zones.Zone;
import com.nsoz.mob.Mob;
import com.nsoz.network.NoService;
import com.nsoz.network.Service;
import com.nsoz.option.SkillOption;
import com.nsoz.server.GameData;
import com.nsoz.skill.Skill;
import com.nsoz.skill.SkillFactory;
import com.nsoz.util.NinjaUtils;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

public class Pet extends Char {
    public static HashMap<String, List<Pet>> pet_bot = null;
    private static int idBase = -9000000;
    public Char isNhanBan; 
    public int damePercent;
    public short selectSkillId;
    public short bodyPet;
    public short legPet;
    public Char human; 
    public boolean isUpdate;

    

    @Setter
    private IAttack attack;

    @Setter
    @Getter
    private IMove move;
    private Char player;
    
    public Pet(Char _char, int damePercent, String name, short head, short body, short leg) {
        super(190000);
        this.isHuman = true; 
        this.isPet = false;  
        this.human = _char;
        this.damePercent = damePercent; 
        this.name = name;
        this.head = head; 
        this.bodyPet = body; 
        this.legPet = leg; 
        this.options = new int[ItemManager.getInstance().getOptionSize()];
        this.em = new EffectManager(this);
        this.player = player;
    }
    
    public void setDefault() {
        try {
            this.bag = new Item[0];
            this.box = new Item[0];
            this.equipment = new Equip[16];
            this.fashion = new Equip[16];
            this.mount = new Mount[5];
            this.bijuu = new Item[5];
            this.level = 130;
            this.classId = 2;
            this.isBot = true;
            Item item1 = ItemFactory.getInstance().newItem(194);
            Equip equip1 = Converter.getInstance().toEquip(item1);
            equip1.isLock = true; 
            this.equipment[1] = equip1;

            Item item2 = ItemFactory.getInstance().newItem(620);
            Equip equip2 = Converter.getInstance().toEquip(item2);
            equip2.isLock = true;
            this.equipment[2] = equip2;

            Item item3 = ItemFactory.getInstance().newItem(622);
            Equip equip3 = Converter.getInstance().toEquip(item3);
            equip3.isLock = true;
            this.equipment[6] = equip3;

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void create() {
        Bot bot = Bot.builder().id(-(this.classId + 100))
                .name(this.name)
                .level(this.level)
                .typePk(Char.PK_DOSAT)
                .classId((byte) this.classId)
                .build();
        bot.setDefault();

        FashionCustom fashionCustom = FashionCustom.builder()
                .head(head)
                .body(bodyPet)
                .leg(legPet)
                .weapon((short) -1)
                .build();
        bot.setFashionStrategy(fashionCustom);
        setFashion();
        
        AbilityCustom abilityCustom = AbilityCustom.builder()
                .hp(human.maxHP > 50000 ? human.maxHP * 8 : 50000)
                .mp(human.maxHP > 50000 ? human.maxHP * 8 : 50000)
                .damage(human.damage)
                .damage2(human.damage2)
                .miss(human.miss)
                .exactly(human.exactly)
                .fatal(human.fatal)
                .speed(human.speed)
                .reactDame(human.reactDame)
                .resFire(human.resFire)
                .resIce(human.resIce)
                .resWind(human.resWind)
                .build();
        bot.setAbilityStrategy(abilityCustom);

        bot.setAbility();

        AttackAround attackAround = new AttackAround();
        List<Skill> skills = GameData.getInstance().getAllSkill((byte) bot.classId, bot.level);
    
        for (Skill skill : skills) {
    
            if (skill.template.type == Skill.SKILL_AUTO_USE) {
                for (SkillOption option : skill.options) {
                    bot.optionsSupportSkill[option.optionTemplate.id] += option.param;
                }
            }
    
            if (skill.template.id == SkillName.NHAN_THUAT_KAGE_BUNSHIN_1
                    || skill.template.id == SkillName.NHAN_THUAT_KAGE_BUNSHIN_2
                    || skill.template.id == SkillName.NHAN_THUAT_KAGE_BUNSHIN_3
                    || skill.template.id == SkillName.NHAN_THUAT_KAGE_BUNSHIN_4
                    || skill.template.id == SkillName.NHAN_THUAT_KAGE_BUNSHIN_5
                    || skill.template.id == SkillName.NHAN_THUAT_KAGE_BUNSHIN_6) {
                continue;
            }
            
            attackAround.addSkill(skill);
        }
        bot.setAttack(attackAround);
        bot.setMove(new MoveToTarget(human));
        bot.options = human.options;
        bot.setEm(human.getEm().clone(bot));
        bot.options[99] += 300;
        bot.setFashion();
        bot.recovery();
        setXY(human.x, human.y);
    }
    

    
    @Override
    public EventPoint getEventPoint() {
        return human.getEventPoint();
    }
    
    @Override
    public World findWorld(byte type) {
        if (isPet) {
            return human.findWorld(type);
        }
        return super.findWorld(type);
    }

    @Override
    public boolean isMeCanAttackOtherPlayer(Char cAtt) {
        if (isPet) {
            return human.isMeCanAttackOtherPlayer(cAtt);
        }
        return super.isMeCanAttackOtherPlayer(cAtt);
    }

    @Override
    public boolean isMeCanAttackNpc(Mob cAtt) {
        if (isPet) {
            return human.isMeCanAttackNpc(cAtt);
        }
        return super.isMeCanAttackNpc(cAtt);

    }

    @Override
    public void addMp(int add) {
        if (!isPet) {
            this.mp += add; 
        }
    }

    @Override
    public void setAbility() {
        super.setAbility();
        if (this.isPet) {
            this.damage = this.damage * damePercent / 100; 
            this.damage2 = damage;
            this.damage2 -= damage / 10;
        }
    }

    public void move(short x, short y) {
        this.x = x;
        this.y = y;
        zone.getService().playerMove(this);
    }
    
    @Override
    public void selectSkill(short templateId) {
        try {
            super.selectSkill(templateId);
        } finally {
            if (selectedSkill != null) {
                if (selectedSkill.template.type == Skill.SKILL_CLICK_USE_ATTACK) {
                    selectSkillId = (short) selectedSkill.template.id;
                }
            }
        }
    }
    
    @Override
    public void close() {
        this.isDead = true;
    }

    @Override
    public Service getService() {
        return NoService.getInstance();
    }

    @Override
    public void updateEveryHalfSecond() {
        super.updateEveryHalfSecond();
        if (!isDead) {
            if (isPet && classId == 6) {
                synchronized (vSkillFight) {
                    if (!vSkillFight.isEmpty()) {
                        Skill firstSkill = vSkillFight.get(0);
                        if (!firstSkill.isCooldown() && firstSkill.template.type == Skill.SKILL_CLICK_USE_BUFF) {
                            human.useSkillBuff((byte) (human.x > this.x ? 1 : -1), firstSkill);
                        }
                    }
                }
            }
        }
    }
}

