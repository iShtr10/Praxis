package com.shatter.praxis.tier;

import com.shatter.praxis.Praxis;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public enum Tier {

    I(1, "I", 0xAAAAAA),      // Gris
    II(2, "II", 0x55FF55),    // Verde
    III(3, "III", 0x5555FF),  // Azul
    IV(4, "IV", 0xAA55FF),    // Violeta
    V(5, "V", 0xFFAA00),      // Dorado
    VI(6, "VI", 0xFF5555),    // Rojo
    VII(7, "VII", 0x3DDBB0);  // Verde agua

    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 7;

    public static final Codec<Tier> CODEC = Codec.INT.comapFlatMap(
            level -> isValidLevel(level)
                    ? DataResult.success(values()[level - 1])
                    : DataResult.error(() -> "Tier fuera de rango (" + MIN_LEVEL + "-" + MAX_LEVEL + "): " + level),
            Tier::level);

    public static final StreamCodec<ByteBuf, Tier> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(Tier::byLevelClamped, Tier::level);

    private final int level;
    private final String numeral;
    private final int color;

    Tier(int level, String numeral, int color) {
        this.level = level;
        this.numeral = numeral;
        this.color = color;
    }

    public int level() {
        return level;
    }

    public String numeral() {
        return numeral;
    }

    public int color() {
        return  color;
    }

    public int argb() {
        return 0xFF000000 | color;
    }

    public boolean isMax() {
        return level == MAX_LEVEL;
    }

    public Tier next() {
        return isMax() ? null : byLevel(level + 1);
    }

    public Tier previous() { return level == MIN_LEVEL ? null : byLevel(level -1); }

    public Component displayName() {
        return Component.translatable("tooltip.praxis.tier", numeral).withStyle(Style.EMPTY.withColor(color));
    }

    public Component displayNameBold() {
        return Component.translatable("tooltip.praxis.tier", numeral).withStyle(Style.EMPTY.withColor(color)).withStyle(ChatFormatting.BOLD);
    }

    public ResourceLocation id() {
        return ResourceLocation.fromNamespaceAndPath(Praxis.MOD_ID, "tier_" + level);
    }

    public static Tier byLevel(int level) {
        if (level < MIN_LEVEL || level > MAX_LEVEL) {
            throw new IllegalArgumentException("Tier out of range: " + level);
        }
        return values()[level - 1];
    }

    public static boolean isValidLevel(int level) {
        return level >= MIN_LEVEL && level <= MAX_LEVEL;
    }

    public static Tier byLevelClamped(int level) {
        return values()[Math.max(MIN_LEVEL, Math.min(MAX_LEVEL, level)) - 1];
    }
}