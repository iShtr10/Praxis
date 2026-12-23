package com.shatter.praxis.skill;

public final class EnchanterXp {

    private static final long MILLI_XP_PER_REQUIRED_LEVEL = 2_500L;

    private EnchanterXp() {}

    public static long milliXpFor(int requiredLevel) {
        return Math.max(0, requiredLevel) * MILLI_XP_PER_REQUIRED_LEVEL;
    }
}