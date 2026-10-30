package com.shatter.praxis.skill;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;

public final class WoodcuttingXp {

    private static final long BASE_LOG_XP = 3;

    private static final long NETHER_STEM_XP = 5;

    private WoodcuttingXp() {}

    public static long xpFor(BlockState state) {
        /*
        Validar siempre primero CRIMSOM_STEMS y WARPED_STEMS
        sino el bloque sale siempre por el tag de LOGS y nunca otorga la XP extra
        que tienen estas maderas.
         */
        if (state.is(BlockTags.CRIMSON_STEMS) || state.is(BlockTags.WARPED_STEMS)) {
            return NETHER_STEM_XP;
        }
        if (state.is(BlockTags.LOGS)) {
            return BASE_LOG_XP;
        }

        return 0L;
    }
}