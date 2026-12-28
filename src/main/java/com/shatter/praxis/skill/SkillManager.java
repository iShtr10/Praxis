package com.shatter.praxis.skill;

import com.shatter.praxis.advancement.PraxisAdvancements;
import com.shatter.praxis.registry.PraxisAttachments;
import com.shatter.praxis.registry.PraxisRegistries;
import com.shatter.praxis.buff.BuffManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;

public class SkillManager {

    @Nullable
    public static SkillDefinition getDefinition(Player player, Skill skill) {
        return player.level().registryAccess()
                .lookupOrThrow(PraxisRegistries.SKILL_DEFINITION_KEY)
                .getValue(skill.getId());
    }

    public static long getXp(Player player, Skill skill) {
        return player.getData(PraxisAttachments.PLAYER_SKILLS).getXp(skill);
    }

    public static int getLevel(Player player, Skill skill) {
        SkillDefinition def = getDefinition(player, skill);
        return def == null ? 0 : def.levelForXp(getXp(player, skill));
    }

    public static boolean isMaxLevel(Player player, Skill skill) {
        SkillDefinition def = getDefinition(player, skill);
        return def != null && getXp(player, skill) >= def.maxXp();
    }

    public static long getNextLevelXp(Player player, Skill skill) {
        SkillDefinition def = getDefinition(player, skill);
        if (def == null) return -1L;

        int level = def.levelForXp(getXp(player, skill));
        if (level >= def.maxLevel()) return -1L;

        return def.xpForLevel(level + 1);
    }

    public static void addXp(ServerPlayer player, Skill skill, long amount) {
        SkillDefinition def = getDefinition(player, skill);
        if (def == null) return;

        PlayerSkills skills = player.getData(PraxisAttachments.PLAYER_SKILLS);
        long oldXp = skills.getXp(skill);
        long newXp = Math.max(0L, Math.min(oldXp + amount, def.maxXp()));
        skills.setXp(skill, newXp);
        player.setData(PraxisAttachments.PLAYER_SKILLS, skills);
        PraxisAdvancements.checkSkills(player, def, oldXp, newXp);

        int oldLevel = def.levelForXp(oldXp);
        int newLevel = def.levelForXp(newXp);
        if (newLevel != oldLevel) {
            BuffManager.refresh(player);

            if (newLevel > oldLevel) {
                XpNotifier.showLevelUp(player, skill);
            }
        }
    }

    public static void awardXp(ServerPlayer player, Skill skill, long amount) {
        if (amount <= 0) return;

        SkillDefinition def = getDefinition(player, skill);
        if (def == null) return;

        long room = Math.max(0L, def.maxXp() - getXp(player, skill));
        long applied = Math.min(amount, room);
        long overflow = amount - applied;

        addXp(player, skill, amount);
        KnowledgeManager.awardFromSkillXp(player, applied, overflow);
    }

    public static void awardMilliXp(ServerPlayer player, Skill skill, long milliXp) {
        if (milliXp <= 0) return;

        long whole = player.getData(PraxisAttachments.XP_REMAINDERS).add(skill, milliXp);
        if (whole > 0) {
            awardXp(player, skill, whole);
        }
    }

    /*
     Metodos usados por los comandos de /praxis
     No pasan por awardXp: no muestran mensaje ni cuentan como XP ganada en juego.
     */

    // Fija la XP exacta, recortada entre 0 y la XP del nivel maximo
    public static void setXp(ServerPlayer player, Skill skill, long xp) {
        SkillDefinition def = getDefinition(player, skill);
        if (def == null) return;

        PlayerSkills skills = player.getData(PraxisAttachments.PLAYER_SKILLS);
        long oldXp = skills.getXp(skill);
        long newXp = Math.max(0L, Math.min(xp, def.maxXp()));
        skills.setXp(skill, newXp);
        player.setData(PraxisAttachments.PLAYER_SKILLS, skills);
        PraxisAdvancements.checkSkills(player, def, oldXp, newXp);

        /*
         * Recalcula los buffos al usar el comando setLevel, setMax & resetSkill.
         * Sin esto los buffos quedan desactualizados
         * hasta que se llame a refresh en otro momento
         */
        if (def.levelForXp(newXp) != def.levelForXp(oldXp)) {
            BuffManager.refresh(player);
        }
    }

    // Deja la skill justo en el umbral del nivel pedido (recortado entre 0 y max_level)
    public static void setLevel(ServerPlayer player, Skill skill, int level) {
        SkillDefinition def = getDefinition(player, skill);
        if (def == null) return;

        int clamped = Math.max(0, Math.min(level, def.maxLevel()));
        setXp(player, skill, def.xpForLevel(clamped));
    }

    public static void setMax(ServerPlayer player, Skill skill) {
        SkillDefinition def = getDefinition(player, skill);
        if (def == null) return;

        setXp(player, skill, def.maxXp());
    }

    // XP en 0 y tambien se descartan los decimales acumulados (milesimas) de esa skill
    public static void resetSkill(ServerPlayer player, Skill skill) {
        setXp(player, skill, 0L);

        XpRemainders remainders = player.getData(PraxisAttachments.XP_REMAINDERS);
        remainders.clear(skill);
        player.setData(PraxisAttachments.XP_REMAINDERS, remainders);
    }
}