package com.shatter.praxis.skill;

import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import io.netty.buffer.ByteBuf;

import java.util.HashMap;
import java.util.Map;

public class PlayerSkills {

    public static final Codec<PlayerSkills> CODEC =
            Codec.unboundedMap(Identifier.CODEC, Codec.LONG)
                    .xmap(data -> new PlayerSkills(data), PlayerSkills::asMap);

    public static final StreamCodec<ByteBuf, PlayerSkills> STREAM_CODEC =
            ByteBufCodecs.<ByteBuf, Identifier, Long, Map<Identifier, Long>>map(
                    HashMap::new,
                    Identifier.STREAM_CODEC,
                    ByteBufCodecs.VAR_LONG)
                    .map(data -> new PlayerSkills(data), PlayerSkills::asMap);

    private final Map<Identifier, Long> xp;

    public PlayerSkills() {
        this.xp = new HashMap<>();
    }

    public PlayerSkills(Map<Identifier, Long> data) {
        this.xp = new HashMap<>(data); // Copia mutable
    }

    public Map<Identifier, Long> asMap() {
        return Map.copyOf(xp);
    }

    public long getXp(Skill skill) {
        return xp.getOrDefault(skill.getId(), 0L);
    }

    public void setXp(Skill skill, long amount) {
        xp.put(skill.getId(), Math.max(0L, amount));
    }

    public void addXp(Skill skill, long amount) {
        setXp(skill, getXp(skill) + amount);
    }
}