package com.shatter.praxis.skill;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class PlayerKnowledge {

    public static final int UNITS_PER_KNOWLEDGE = 1000;

    public static final Codec<PlayerKnowledge> CODEC =
            Codec.LONG.xmap(PlayerKnowledge::new, PlayerKnowledge::getMilli);

    public static final StreamCodec<ByteBuf, PlayerKnowledge> STREAM_CODEC =
            ByteBufCodecs.VAR_LONG.map(PlayerKnowledge::new, PlayerKnowledge::getMilli);

    private long milli;

    public PlayerKnowledge() {
        this(0L);
    }

    public PlayerKnowledge(long milli) {
        this.milli = Math.max(0L, milli);
    }

    public long getMilli() {
        return milli;
    }

    public long getWhole() {
        return milli / UNITS_PER_KNOWLEDGE;
    }

    public void addMilli(long amount) {
        milli = Math.max(0L, milli + amount);
    }
}