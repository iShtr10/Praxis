package com.shatter.praxis.skill;

import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;

import java.util.Map;

public final class MiningXp {

    private static final long DEFAULT_ORE_XP = 8;

    private static final Map<TagKey<Block>, Long> ORE_XP = Map.ofEntries(
            Map.entry(Tags.Blocks.ORES_COAL, 5L),
            Map.entry(Tags.Blocks.ORES_COPPER, 6L),
            Map.entry(Tags.Blocks.ORES_IRON, 10L),
            Map.entry(Tags.Blocks.ORES_QUARTZ, 10L),
            Map.entry(Tags.Blocks.ORES_LAPIS, 12L),
            Map.entry(Tags.Blocks.ORES_REDSTONE, 12L),
            Map.entry(Tags.Blocks.ORES_GOLD, 20L),
            Map.entry(Tags.Blocks.ORES_DIAMOND, 40L),
            Map.entry(Tags.Blocks.ORES_EMERALD, 40L)
    );

    private MiningXp() {}

    public  static long xpFor(BlockState state) {
        if (!state.is(Tags.Blocks.ORES)) return  0L;

        long best = 0L;
        for (Map.Entry<TagKey<Block>, Long> entry : ORE_XP.entrySet()) {
            if (state.is(entry.getKey())) {
                best = Math.max(best, entry.getValue());
            }
        }
        return best > 0L ? best : DEFAULT_ORE_XP;
    }
}