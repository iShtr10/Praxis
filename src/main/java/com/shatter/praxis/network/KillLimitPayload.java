package com.shatter.praxis.network;

import com.shatter.praxis.Praxis;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record KillLimitPayload(Identifier entityType, int remainingTicks)
    implements CustomPacketPayload {

    public static final Type<KillLimitPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(Praxis.MOD_ID, "kill_limit"));

    public static final StreamCodec<ByteBuf, KillLimitPayload> STREAM_CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, KillLimitPayload::entityType,
            ByteBufCodecs.VAR_INT, KillLimitPayload::remainingTicks,
            KillLimitPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}