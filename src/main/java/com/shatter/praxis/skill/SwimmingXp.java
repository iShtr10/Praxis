package com.shatter.praxis.skill;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;

import java.util.List;

public final class SwimmingXp {

    public static final long XP_PER_50_M = 2;
    public static final long CM_PER_50_M = 5_000;

    public static final int CHECK_TICKS = 20;

    public static final long MAX_CM_PER_CHECK = 8_000;
    private static final List<Identifier> DISTANCE_STATS = List.of(
            Stats.SWIM_ONE_CM,
            Stats.WALK_ON_WATER_ONE_CM,
            Stats.WALK_UNDER_WATER_ONE_CM,
            Stats.BOAT_ONE_CM
    );

    private SwimmingXp() {}

    public static long totalDistanceCm(ServerPlayer player) {
        long total = 0L;
        for (Identifier stat : DISTANCE_STATS) {
            total += player.getStats().getValue(Stats.CUSTOM.get(stat));
        }
        return total;
    }
}