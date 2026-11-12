package com.shatter.praxis.loot;

import com.mojang.serialization.MapCodec;
import com.shatter.praxis.Praxis;
import com.shatter.praxis.registry.PraxisLootConditions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

public class ModdedChestCondition  implements LootItemCondition{

    public static final ModdedChestCondition INSTANCE = new ModdedChestCondition();
    public static final MapCodec<ModdedChestCondition> CODEC = MapCodec.unit(INSTANCE);

    private ModdedChestCondition() {}

    @Override
    public LootItemConditionType getType() {
        return PraxisLootConditions.MODDED_CHEST.get();
    }

    @Override
    public boolean test(LootContext context) {
        ResourceLocation id = context.getQueriedLootTableId();
        if (id == null) return false;

        String namespace = id.getNamespace();
        if (namespace.equals("minecraft") || namespace.equals(Praxis.MOD_ID)) return false;

        String path = id.getPath();
        return path.startsWith("chests/") || path.contains("/chests/");
    }
}