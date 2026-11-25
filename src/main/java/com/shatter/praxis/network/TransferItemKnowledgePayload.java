package com.shatter.praxis.network;

import com.shatter.praxis.Praxis;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record TransferItemKnowledgePayload(int containerId, int slotIndex, int amount) implements CustomPacketPayload {

    public static final Type<TransferItemKnowledgePayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(Praxis.MOD_ID, "transfer_item_knowledge"));

    public static final StreamCodec<ByteBuf, TransferItemKnowledgePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, TransferItemKnowledgePayload::containerId,
            ByteBufCodecs.VAR_INT, TransferItemKnowledgePayload::slotIndex,
            ByteBufCodecs.INT, TransferItemKnowledgePayload::amount,
            TransferItemKnowledgePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}