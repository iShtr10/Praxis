package com.shatter.praxis.registry;

import com.shatter.praxis.Praxis;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class PraxisTags {

    public static final TagKey<Item> TIERABLE = item("tierable");

    private static TagKey<Item> item(String name) {
        return TagKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(Praxis.MOD_ID, name));
    }
}