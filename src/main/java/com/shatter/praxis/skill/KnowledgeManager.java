package com.shatter.praxis.skill;

import com.shatter.praxis.advancement.PraxisAdvancements;
import com.shatter.praxis.network.PlayerSounds;
import com.shatter.praxis.registry.PraxisAttachments;
import com.shatter.praxis.tier.ItemKnowledge;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class KnowledgeManager {

    private KnowledgeManager() {}

    public static final int[] TRANSFER_AMOUNTS = {10, 100};

    public static long get(Player player) {
        return player.getData(PraxisAttachments.PLAYER_KNOWLEDGE).getWhole();
    }

    public static long getMilli(Player player) {
        return player.getData(PraxisAttachments.PLAYER_KNOWLEDGE).getMilli();
    }

    public static void addMilli(ServerPlayer player, long milli) {
        if (milli == 0) return;

        PlayerKnowledge knowledge = player.getData(PraxisAttachments.PLAYER_KNOWLEDGE);
        knowledge.addMilli(milli);
        player.setData(PraxisAttachments.PLAYER_KNOWLEDGE, knowledge);
    }

    public static void setMilli(ServerPlayer player, long milli) {
        player.setData(PraxisAttachments.PLAYER_KNOWLEDGE, new PlayerKnowledge(milli));
    }

    public static void awardFromSkillXp(ServerPlayer player, long appliedXp, long overflowXp) {
        long milli = 0L;

        if (overflowXp > 0) {
            milli += KnowledgeXp.milliFor(overflowXp);
        }
        if (appliedXp > 0 && player.getRandom().nextFloat() < KnowledgeXp.CHANCE_BELOW_MAX) {
            milli += KnowledgeXp.milliFor(appliedXp);
        }
        if (milli <= 0) return;

        addMilli(player, milli);
    }

    public static boolean isTransferAmount(int amount) {
        for (int allowed : TRANSFER_AMOUNTS) {
            if (allowed == amount) return true;
        }
        return false;
    }

    public static void transferToSkill(ServerPlayer player, Skill skill, int amount) {
        if(!isTransferAmount(amount)) return;

        SkillDefinition def = SkillManager.getDefinition(player, skill);
        if (def == null) return;
        if (SkillManager.getXp(player, skill) <= 0L) return;

        long room = def.maxXp() - SkillManager.getXp(player, skill);
        if (room <= 0L) return;

        long cost = (long) amount * PlayerKnowledge.UNITS_PER_KNOWLEDGE;
        if (getMilli(player) < cost) return;

        long applied = Math.min(amount, room);
        int levelBefore = SkillManager.getLevel(player, skill);

        addMilli(player, -applied * PlayerKnowledge.UNITS_PER_KNOWLEDGE);
        SkillManager.addXp(player, skill, applied);

        if (SkillManager.getLevel(player, skill) == levelBefore) {
            PlayerSounds.knowledgeTransferred(player);
        }
    }


    public static final int ITEM_TRANSFER_MAX = -1;

    public enum ItemTransferResult { APPLIED, NOT_ENOUGH, INVALID }

    public static ItemTransferResult transferToItem(ServerPlayer player, ItemStack stack, int amount) {
        boolean max = amount == ITEM_TRANSFER_MAX;
        if (!max && !isTransferAmount(amount)) return ItemTransferResult.INVALID;
        if (player.isCreative() || player.isSpectator()) return ItemTransferResult.INVALID;
        if (stack.isEmpty() || stack.getCount() != 1) return ItemTransferResult.INVALID;

        RegistryAccess access = player.level().registryAccess();
        long missingWhole = itemMissingWhole(access, stack);
        if (missingWhole <= 0L) return ItemTransferResult.INVALID;

        long available = get(player);
        if (available <= 0L) return ItemTransferResult.NOT_ENOUGH;
        if (!max && available < amount) return ItemTransferResult.NOT_ENOUGH;

        long whole = Math.min(max ? available : amount, missingWhole);

        addMilli(player, -whole * PlayerKnowledge.UNITS_PER_KNOWLEDGE);
        ItemKnowledge.addMilli(access, stack, whole * ItemKnowledge.UNITS_PER_KNOWLEDGE);
        PraxisAdvancements.checkItemKnowledge(player, stack);
        PraxisAdvancements.award(player, PraxisAdvancements.BALL_KNOWLEDGE);

        return ItemTransferResult.APPLIED;
    }

    public static long itemMissingWhole(RegistryAccess access, ItemStack stack) {
        if (!ItemKnowledge.canGain(access, stack)) return 0L;
        long capMilli = ItemKnowledge.requiredWhole(access, stack) * ItemKnowledge.UNITS_PER_KNOWLEDGE;
        long missingMilli = capMilli - ItemKnowledge.getMilli(stack);
        return (missingMilli + ItemKnowledge.UNITS_PER_KNOWLEDGE - 1) / ItemKnowledge.UNITS_PER_KNOWLEDGE;
    }
}