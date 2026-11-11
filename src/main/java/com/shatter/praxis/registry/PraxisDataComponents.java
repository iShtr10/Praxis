package com.shatter.praxis.registry;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.tier.Tier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class PraxisDataComponents {

    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, Praxis.MOD_ID);

    public static final Supplier<DataComponentType<Tier>> TIER =
            DATA_COMPONENTS.register("tier", () -> DataComponentType.<Tier>builder()
                    .persistent(Tier.CODEC)
                    .networkSynchronized(Tier.STREAM_CODEC)
                    .build());
}