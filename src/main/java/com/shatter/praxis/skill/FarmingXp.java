package com.shatter.praxis.skill;

import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class FarmingXp {

    private static final long CROP_XP = 2;

    public static final long BREEDING_XP = 10;

    private FarmingXp() {}

    public static long cropXp(BlockState state) {
        return Harvests.isRipe(state) ? CROP_XP : 0L;
    }

    public static long harvestXp() {
        return CROP_XP;
    }
}