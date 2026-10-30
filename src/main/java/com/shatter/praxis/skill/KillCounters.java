package com.shatter.praxis.skill;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public class KillCounters {

    public record Counter(int count, long lastKill, long penaltyUntil) {

        public static final Counter EMPTY = new Counter(0, 0L, 0L);

        public static final Codec<Counter> CODEC =  RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("count").forGetter(Counter::count),
                Codec.LONG.fieldOf("last_kill").forGetter(Counter::lastKill),
                Codec.LONG.fieldOf("penalty_until").forGetter(Counter::penaltyUntil)
        ).apply(instance, Counter::new));
    }

    public static final Codec<KillCounters> CODEC =
        Codec.unboundedMap(ResourceLocation.CODEC, Counter.CODEC)
            .xmap(data -> new KillCounters(data), KillCounters::asMap);

    private final Map<ResourceLocation, Counter> counters;

    public KillCounters() {
        this.counters = new HashMap<>();
    }

    public KillCounters(Map<ResourceLocation, Counter> data) {
        this.counters = new HashMap<>(data); // copia mutable
    }

    public Map<ResourceLocation, Counter> asMap() {
        return Map.copyOf(counters);
    }

    public Counter get(ResourceLocation id) {
        return counters.getOrDefault(id, Counter.EMPTY);
    }

    public void put(ResourceLocation id, Counter counter) {
        counters.put(id, counter);
    }
}