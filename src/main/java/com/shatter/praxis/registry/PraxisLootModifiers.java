package com.shatter.praxis.registry;

import com.mojang.serialization.MapCodec;
import com.shatter.praxis.Praxis;
import com.shatter.praxis.loot.RollItemTiersModifier;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class PraxisLootModifiers {

    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, Praxis.MOD_ID);

    public static final Supplier<MapCodec<RollItemTiersModifier>> ROLL_ITEM_TIERS =
            LOOT_MODIFIERS.register("roll_item_tiers", () -> RollItemTiersModifier.CODEC);
}