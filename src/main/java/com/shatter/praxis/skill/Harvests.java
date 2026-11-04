package com.shatter.praxis.skill;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class Harvests {

    private static final int COCOA_MAX_AGE = 2;
    private static final int NETHER_WART_MAX_AGE = 3;
    private static final int SWEET_BERRY_MIN_AGE = 2;

    private Harvests() {}

    public static boolean isRipe(BlockState state) {
        if (state.getBlock() instanceof CropBlock crop) return crop.isMaxAge(state);
        if (state.is(Blocks.COCOA)) return state.getValue(CocoaBlock.AGE) >= COCOA_MAX_AGE;
        if (state.is(Blocks.NETHER_WART)) return state.getValue(NetherWartBlock.AGE) >= NETHER_WART_MAX_AGE;
        if (state.is(Blocks.SWEET_BERRY_BUSH)) return state.getValue(SweetBerryBushBlock.AGE) >= SWEET_BERRY_MIN_AGE;
        return hasGlowBerries(state);
    }

    public static boolean isRipeBerryPlant(BlockState state) {
        return isRipe(state) && (state.is(Blocks.SWEET_BERRY_BUSH) || hasGlowBerries(state));
    }

    public static boolean isMelon(BlockState state) {
        return state.is(Blocks.MELON);
    }

    private static boolean hasGlowBerries(BlockState state) {
        return state.getBlock() instanceof CaveVines && state.hasProperty(CaveVines.BERRIES) && state.getValue(CaveVines.BERRIES);
    }
}