package com.shatter.praxis.advancement;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.registry.PraxisRegistries;
import com.shatter.praxis.skill.Skill;
import com.shatter.praxis.skill.SkillDefinition;
import com.shatter.praxis.skill.SkillManager;
import com.shatter.praxis.tier.ItemKnowledge;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class PraxisAdvancements {

    public static final String TIERING = "tiering";
    public static final String DOOMSCROLLING = "doomscrolling";
    public static final String TIER_MAXXING = "tier_maxxing";
    public static final String READY_TO_FIGHT = "ready_to_fight";
    public static final String BALL_KNOWLEDGE = "ball_knowledge";
    public static final String SKILLED_PLAYER = "skilled_player";
    public static final String COMPLETED_BUT_NOT_MAXED = "completed_but_not_maxed";
    public static final String THE_MAN = "the_man";

    private PraxisAdvancements() {}

    public static void award(ServerPlayer player, String name) {
        AdvancementHolder holder = player.level().getServer().getAdvancements()
                .get(Identifier.fromNamespaceAndPath(Praxis.MOD_ID, name));
        if (holder != null) {
            player.getAdvancements().award(holder, "done");
        }
    }

    public static void checkItemKnowledge(ServerPlayer player, ItemStack stack) {
        if (ItemKnowledge.isReady(player.level().registryAccess(), stack)) {
            award(player, TIER_MAXXING);
        }
    }

    public static void checkSkills(ServerPlayer player, SkillDefinition def, long oldXp, long newXp) {
        if (oldXp == 0 && newXp > 0) {
            int unlocked = 0;
            for (Skill skill : PraxisRegistries.SKILL_REGISTRY) {
                if (SkillManager.getXp(player, skill) > 0) unlocked++;
            }
            if (unlocked == 1) award(player, SKILLED_PLAYER);
            if (unlocked == PraxisRegistries.SKILL_REGISTRY.size()) award(player, COMPLETED_BUT_NOT_MAXED);
        }

        if (oldXp < def.maxXp() && newXp >= def.maxXp()) {
            for (Skill skill : PraxisRegistries.SKILL_REGISTRY) {
                if (!SkillManager.isMaxLevel(player, skill)) return;
            }
            award(player, THE_MAN);
        }
    }
}

