package com.shatter.praxis.network;

import com.shatter.praxis.Praxis;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record AchievementLogoPayload(int gemTier, int scrollTier) implements CustomPacketPayload {

    public static final Type<AchievementLogoPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(Praxis.MOD_ID, "achievement_logos"));

    public static final StreamCodec<ByteBuf, AchievementLogoPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, AchievementLogoPayload::gemTier,
            ByteBufCodecs.VAR_INT, AchievementLogoPayload::scrollTier,
            AchievementLogoPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}