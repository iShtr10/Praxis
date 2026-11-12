package com.shatter.praxis.registry;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.loot.ModdedChestCondition;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class PraxisLootConditions {

    public static final DeferredRegister<LootItemConditionType> LOOT_CONDITIONS =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, Praxis.MOD_ID);

    public static final Supplier<LootItemConditionType> MODDED_CHEST =
            LOOT_CONDITIONS.register("modded_chest",
                    () -> new LootItemConditionType(ModdedChestCondition.CODEC));
}