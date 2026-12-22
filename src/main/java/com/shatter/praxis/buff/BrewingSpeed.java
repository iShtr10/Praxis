package com.shatter.praxis.buff;

import com.shatter.praxis.registry.PraxisBuffs;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class BrewingSpeed {

    private static final double RADIUS = 7.0;

    private BrewingSpeed() {}

    public static double bonusAt(Level level, BlockPos pos) {
        Vec3 center = Vec3.atCenterOf(pos);
        double best = 0.0;

        for (Player player : level.players()) {
            if (player.isSpectator()) continue;
            if (player.distanceToSqr(center) > RADIUS * RADIUS) continue;

            best = Math.max(best, BuffManager.getValue(player, PraxisBuffs.BREWING_SPEED.get()));
        }
        return best;
    }
}