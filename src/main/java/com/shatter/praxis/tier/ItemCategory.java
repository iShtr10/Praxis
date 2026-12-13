package com.shatter.praxis.tier;

import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import net.neoforged.neoforge.common.ItemAbilities;
import org.jetbrains.annotations.Nullable;
import org.w3c.dom.Attr;

public enum ItemCategory {
    PICKAXE,
    AXE,
    SHOVEL,
    HOE,
    SWORD,
    MACE,
    TRIDENT,
    BOW,
    CROSSBOW,
    FISHING_ROD,
    ARMOR,
    SHIELD,
    ELYTRA;

    private static final TagKey<Item> MACES = common("tools/mace");
    private static final TagKey<Item> TRIDENTS = common("tools/trident");
    private static final TagKey<Item> BOWS = common("tools/bow");
    private static final TagKey<Item> CROSSBOWS = common("tools/crossbow");
    private static final TagKey<Item> FISHING_RODS = common("tools/fishing_rod");
    private static final TagKey<Item> SHIELDS = common("tools/shield");

    private static TagKey<Item> common(String path) {
        return ItemTags.create(Identifier.fromNamespaceAndPath("c", path));
    }

    @Nullable
    public static ItemCategory of(ItemStack stack) {
        if (stack.isEmpty()) return null;
        Item item = stack.getItem();

        /*
            NO CAMBIAR ORDEN

            El orden importa y pueden confundirse los beneficios si se modifica el orden
            actual de los condicionales.
        */
        if (isArmor(stack) || stack.is(Items.TURTLE_HELMET)) return ARMOR;
        if (stack.is(Items.ELYTRA)) return ELYTRA;
        if (item instanceof ShieldItem || stack.is(SHIELDS)) return SHIELD;
        if (item instanceof BowItem || stack.is(BOWS)) return BOW;
        if (item instanceof CrossbowItem || stack.is(CROSSBOWS)) return CROSSBOW;
        if (item instanceof FishingRodItem || stack.is(FISHING_RODS)) return FISHING_ROD;
        if (stack.is(Items.TRIDENT) || stack.is(TRIDENTS)) return TRIDENT;
        if (stack.is(Items.MACE) || stack.is(MACES)) return MACE;
        if (stack.canPerformAction(ItemAbilities.SWORD_DIG)) return SWORD;
        if (stack.canPerformAction(ItemAbilities.AXE_DIG)) return AXE;
        if (stack.canPerformAction(ItemAbilities.PICKAXE_DIG)) return PICKAXE;
        if (stack.canPerformAction(ItemAbilities.SHOVEL_DIG)) return SHOVEL;
        if (stack.canPerformAction(ItemAbilities.HOE_DIG)) return HOE;
        return null;
    }

    private static boolean isArmor(ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null || !equippable.slot().isArmor()) return false;

        return stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY)
                .modifiers().stream()
                .anyMatch(entry -> entry.attribute().value() == Attributes.ARMOR.value());
    }
}