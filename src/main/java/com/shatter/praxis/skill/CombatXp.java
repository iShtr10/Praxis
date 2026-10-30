package com.shatter.praxis.skill;

import net.minecraft.world.entity.Mob;

public final class CombatXp {

    public static final double XP_PER_HEALTH = 0.5;

    public static final int SPAWNER_CUTOFF_LEVEL = 4;

    private CombatXp() {}

    public static long xpFor(Mob mob) {
        return Math.max(1L, Math.round(mob.getMaxHealth() * XP_PER_HEALTH));
    }
}