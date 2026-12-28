package com.shatter.praxis.tier;

import com.shatter.praxis.advancement.PraxisAdvancements;
import com.shatter.praxis.registry.PraxisDataComponents;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;

public final class ItemKnowledge {

    public static final int UNITS_PER_KNOWLEDGE = 1000;

    private ItemKnowledge() {}

    public static long getMilli(ItemStack stack) {
        return stack.getOrDefault(PraxisDataComponents.KNOWLEDGE.get(), 0L);
    }

    public static long getWhole(ItemStack stack) {
        return getMilli(stack) / UNITS_PER_KNOWLEDGE;
    }

    public static long requiredWhole(RegistryAccess access, ItemStack stack) {
        Tier tier = ItemTiers.get(stack);
        if (tier == null  || tier.isMax()) {
            return -1L;
        }
        TierDefinition definition = TierDefinition.get(access, tier);
        if (definition == null) {
            return -1L;
        }
        return definition.knowledgeRequired().map(Integer::longValue).orElse(-1L);
    }

    public static boolean isReady(RegistryAccess access, ItemStack stack) {
        long required = requiredWhole(access, stack);
        return required > 0 && getMilli(stack) >= required * UNITS_PER_KNOWLEDGE;
    }

    public static boolean canGain(RegistryAccess access, ItemStack stack) {
        long required = requiredWhole(access, stack);
        return required > 0 && getMilli(stack) < required * UNITS_PER_KNOWLEDGE;
    }

    public static long addMilli(RegistryAccess access, ItemStack stack, long milli) {
        if (milli <= 0 || !canGain(access, stack)) {
            return 0L;
        }
        long cap = requiredWhole(access, stack) * UNITS_PER_KNOWLEDGE;
        long current = getMilli(stack);
        long updated = Math.min(cap, current + milli);
        stack.set(PraxisDataComponents.KNOWLEDGE.get(), updated);
        return updated - current;
    }

    public static void awardMilli(ServerPlayer player, ItemStack stack, long milli) {
        if (player.isCreative() || stack.isEmpty()) {
            return;
        }

        if (addMilli(player.level().registryAccess(), stack, milli) > 0) {
            PraxisAdvancements.checkItemKnowledge(player, stack);
        }
    }

    public static void awardXp(ServerPlayer player, ItemStack stack, long xp) {
        awardMilli(player ,stack, xp * UNITS_PER_KNOWLEDGE);
    }

    public static boolean setMilli(RegistryAccess access, ItemStack stack, long milli) {
        long required = requiredWhole(access, stack);
        if (required <= 0) {
            return false;
        }
        long clamped = Math.max(0L, Math.min(milli, required * UNITS_PER_KNOWLEDGE));
        if (clamped == 0L) {
            stack.remove(PraxisDataComponents.KNOWLEDGE.get());
        } else {
            stack.set(PraxisDataComponents.KNOWLEDGE.get(), clamped);
        }
        return true;
    }
}