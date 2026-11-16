package com.shatter.praxis.loot;

import com.mojang.serialization.MapCodec;
import com.shatter.praxis.registry.PraxisLootConditions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

public class ChestTableCondition implements LootItemCondition {

    public static final ChestTableCondition INSTANCE = new ChestTableCondition();
    public static final MapCodec<ChestTableCondition> CODEC = MapCodec.unit(INSTANCE);

    private ChestTableCondition() {}

    @Override
    public LootItemConditionType getType() {
        return PraxisLootConditions.CHEST_TABLE.get();
    }

    @Override
    public boolean test(LootContext context) {
        ResourceLocation id = context.getQueriedLootTableId();
        if (id == null) return false;

        String path = id.getPath();
        return path.startsWith("chests/") || path.contains("/chests/");
    }
}