package com.shatter.praxis.skill;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;

import java.util.List;

public final class ExplorationXp {

    private static final long BIOME_XP = 80;

    private static final long NETHER_PERCENT = 150;
    private static final long END_PERCENT = 200;

    public static final long XP_PER_100_M = 2;
    public static final long CM_PER_100_M = 10_000;

    public static final int CHECK_TICKS = 20;

    public static final long MAX_CM_PER_CHECK = 800;

    private static final List<ResourceLocation> DISTANCE_STATS = List.of(
            Stats.WALK_ONE_CM,
            Stats.CROUCH_ONE_CM,
            Stats.SPRINT_ONE_CM,
            Stats.HORSE_ONE_CM
    );

    private ExplorationXp() {}

    public static long biomeXp(Holder<Biome> biome) {
        long percent = 100;
        if (biome.is(BiomeTags.IS_END)) {
            percent = END_PERCENT;
        } else if (biome.is(BiomeTags.IS_NETHER)) {
            percent = NETHER_PERCENT;
        }
        return BIOME_XP * percent / 100;
    }

    public static long totalDistanceCm(ServerPlayer player) {
        long total = 0L;
        for (ResourceLocation stat : DISTANCE_STATS) {
            total += player.getStats().getValue(Stats.CUSTOM.get(stat));
        }
        return total;
    }
}