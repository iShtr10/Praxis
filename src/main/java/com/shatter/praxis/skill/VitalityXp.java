package com.shatter.praxis.skill;

public final class VitalityXp {

    public static final long XP_PER_HEALTH = 2;

    private VitalityXp() {}

    public static long milliXpFor(float healed) {
        return Math.round(healed * (double) XpRemainders.UNITS_PER_XP) * XP_PER_HEALTH;
    }
}