package com.shatter.praxis.skill;

import java.util.Properties;

public final class ProtectionXp {

    public static final long XP_PER_DAMAGE = 1;

    private ProtectionXp() {}

    public static long milliXpFor(float damage) {
        return Math.round(damage * (double) XpRemainders.UNITS_PER_XP) * XP_PER_DAMAGE;
    }
}