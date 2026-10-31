package com.shatter.praxis.skill;

import com.shatter.praxis.registry.PraxisAttachments;
import com.shatter.praxis.registry.PraxisRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;

public class SkillManager {

    @Nullable
    public static SkillDefinition getDefinition(Player player, Skill skill) {
        return player.level().registryAccess()
                .registryOrThrow(PraxisRegistries.SKILL_DEFINITION_KEY)
                .get(skill.getId());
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
        long newXp = Math.min(skills.getXp(skill) + amount, def.maxXp());
        skills.setXp(skill, newXp);
        player.setData(PraxisAttachments.PLAYER_SKILLS, skills);
    }

    public static void awardXp(ServerPlayer player, Skill skill, long amount) {
        if (amount <= 0) return;
        addXp(player, skill, amount);
        XpNotifier.show(player, skill);
    }

    public static void awardMilliXp(ServerPlayer player, Skill skill, long milliXp) {
        if (milliXp <= 0) return;

        long whole = player.getData(PraxisAttachments.XP_REMAINDERS).add(skill, milliXp);
        if (whole > 0) {
            awardXp(player, skill, whole);
        }
    }
}