package com.shatter.praxis.registry;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.tier.Tier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.network.codec.ByteBufCodecs;

import java.util.function.Supplier;

public class PraxisDataComponents {

    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, Praxis.MOD_ID);

    public static final Supplier<DataComponentType<Tier>> TIER =
            DATA_COMPONENTS.register("tier", () -> DataComponentType.<Tier>builder()
                    .persistent(Tier.CODEC)
                    .networkSynchronized(Tier.STREAM_CODEC)
                    .build());

    public static final Supplier<DataComponentType<Long>> KNOWLEDGE =
            DATA_COMPONENTS.register("knowledge", () ->
                    DataComponentType.<Long>builder()
                            .persistent(Codec.LONG.validate(value -> value >= 0
                            ? DataResult.success(value)
                                    : DataResult.error(() -> "Negative knowledge: " + value)))
                            .networkSynchronized(ByteBufCodecs.VAR_LONG)
                            .build());
}