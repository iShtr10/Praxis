package com.shatter.praxis.registry;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.loot.ChestTableCondition;
import com.shatter.praxis.loot.ModdedChestCondition;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.mojang.serialization.MapCodec;

import java.util.function.Supplier;

public class PraxisLootConditions {

    public static final DeferredRegister<MapCodec<? extends LootItemCondition>> LOOT_CONDITIONS =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, Praxis.MOD_ID);

    public static final Supplier<MapCodec<ModdedChestCondition>> MODDED_CHEST =
            LOOT_CONDITIONS.register("modded_chest",
                    () -> ModdedChestCondition.CODEC);

    public static final Supplier<MapCodec<ChestTableCondition>> CHEST_TABLE =
            LOOT_CONDITIONS.register("chest_table",
                    () -> ChestTableCondition.CODEC);
}