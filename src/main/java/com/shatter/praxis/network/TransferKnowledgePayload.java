package com.shatter.praxis.network;

import com.shatter.praxis.Praxis;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record TransferKnowledgePayload( ResourceLocation skill, int amount) implements CustomPacketPayload {

    public static final Type<TransferKnowledgePayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(Praxis.MOD_ID, "transfer_knowledge"));

    public static final StreamCodec<ByteBuf, TransferKnowledgePayload> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, TransferKnowledgePayload::skill,
            ByteBufCodecs.VAR_INT, TransferKnowledgePayload::amount,
            TransferKnowledgePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}