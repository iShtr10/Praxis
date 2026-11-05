package com.shatter.praxis.skill;

import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class FoodRegenTracker {

    private static final Map<UUID, Long> ACTIVE_UNTIL = new HashMap<>();

    private FoodRegenTracker() {}

    public static void  mark(ServerPlayer player, int durationTicks) {
        long until = player.level().getGameTime() + durationTicks;
        ACTIVE_UNTIL.merge(player.getUUID(), until, Math::max);
    }

    public static boolean isActive(ServerPlayer player) {
        Long until = ACTIVE_UNTIL.get(player.getUUID());
        return until != null && player.level().getGameTime() < until;
    }

    public static void clear(UUID id) {
        ACTIVE_UNTIL.remove(id);
    }
}