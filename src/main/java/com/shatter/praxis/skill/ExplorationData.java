package com.shatter.praxis.skill;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ExplorationData {

    private static final long NOT_SET = -1L;

    public static final Codec<ExplorationData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    ResourceLocation.CODEC.listOf().fieldOf("visited_biomes")
                            .forGetter(data -> List.copyOf(data.visitedBiomes)),
                    Codec.LONG.fieldOf("last_total_cm").forGetter(data -> data.lastTotalCm),
                    Codec.LONG.fieldOf("pending_cm").forGetter(data -> data.pendingCm)
            ).apply(instance, (biomes, last, pending) -> new ExplorationData(biomes, last, pending)));

    private final Set<ResourceLocation> visitedBiomes;
    private long lastTotalCm;
    private long pendingCm;

    public ExplorationData() {
        this.visitedBiomes = new HashSet<>();
        this.lastTotalCm = NOT_SET;
        this.pendingCm = 0L;
    }

    public ExplorationData(List<ResourceLocation> biomes, long lastTotalCm, long pendingCm) {
        this.visitedBiomes = new HashSet<>(biomes);
        this.lastTotalCm = lastTotalCm;
        this.pendingCm = pendingCm;
    }

    public boolean addBiome(ResourceLocation id) {
        return visitedBiomes.add(id);
    }

    public boolean hasLastTotal() {
        return lastTotalCm != NOT_SET;
    }

    public long getLastTotalCm() {
        return lastTotalCm;
    }

    public void setLastTotalCm(long value) {
        this.lastTotalCm = value;
    }

    public long getPendingCm() {
        return pendingCm;
    }

    public void setPendingCm(long value) {
        this.pendingCm = value;
    }
}