package com.shatter.praxis.tier;

import net.minecraft.core.RegistryAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Random;

public final class TierRoller {

    private TierRoller() {}

    public static double[] chances(RegistryAccess access) {
        double[] chances = new double[Tier.MAX_LEVEL];
        for (Tier tier : Tier.values()) {
            TierDefinition definition = TierDefinition.get(access, tier);
            chances[tier.level() - 1] = definition == null
                    ? 0.0
                    : definition.initialChance().orElse(0.0);
        }
        return chances;
    }
    @Nullable
    public static Tier roll(double[] chances, RandomSource random) {
        for (int level = Tier.MAX_LEVEL; level >= Tier.MIN_LEVEL; level--) {
            double chance = chances[level - 1];
            if (chance > 0.0 && random.nextDouble() < chance) {
                return Tier.byLevel(level);
            }
        }
        return null;
    }

    @Nullable
    public static Tier roll(RegistryAccess access, RandomSource random) {
        return roll(chances(access), random);
    }

    public static boolean rollInto(RegistryAccess access, ItemStack stack, RandomSource random) {
        if (!ItemTiers.canHaveTier(stack) || ItemTiers.get(stack) != null) {
            return false;
        }
        Tier tier = roll(access, random);
        return tier != null && ItemTiers.set(stack, tier);
    }
}