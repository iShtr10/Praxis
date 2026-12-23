package com.shatter.praxis.skill;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.PotionContents;

public final class AlchemyXp {

    private static final long[] XP_BY_LEVEL = {10, 12, 15, 20, 30, 45, 70};

    private static final int TICKS_PER_SECOND = 20;

    private static final int[][] DURATION_MULTIPLIERS = {
            {60, 100},
            {120, 125},
            {180, 150},
            {300, 175},
            {480, 200},
            {900, 250},
            {1800, 300},
            {2700, 350},
            {3600, 400}
    };

    private static final int MAX_MULTIPLIER = 500;

    private static final int OMINOUS_BOTTLE_TICKS = 120_000;

    private AlchemyXp() {
    }

    public static long milliXpFor(PotionContents contents) {
        long total = 0L;
        for (MobEffectInstance effect : contents.getAllEffects()) {
            total += milliXpForEffect(effect.getAmplifier(), effect.getDuration());
        }
        return total;
    }

    public static long milliXpForOminousBottle(int amplifier) {
        return milliXpForEffect(amplifier, OMINOUS_BOTTLE_TICKS);
    }

    private static long milliXpForEffect(int amplifier, int durationTicks) {
        int level = Math.max(1, Math.min(amplifier + 1, XP_BY_LEVEL.length));

        return XP_BY_LEVEL[level - 1] * multiplierPercent(durationTicks) * 10L;
    }

    private static int multiplierPercent(int durationTicks) {
        if (durationTicks == MobEffectInstance.INFINITE_DURATION) return MAX_MULTIPLIER;

        for (int[] step : DURATION_MULTIPLIERS) {
            if (durationTicks <= step[0] * TICKS_PER_SECOND) return step[1];
        }
        return MAX_MULTIPLIER;
    }
}