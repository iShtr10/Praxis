package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.tier.ItemCategory;
import com.shatter.praxis.tier.ItemTiers;
import com.shatter.praxis.tier.Tier;
import com.shatter.praxis.tier.TierBenefit;
import com.shatter.praxis.tier.TierBenefits;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

import java.util.function.DoubleUnaryOperator;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class TierAttributeHandler {

    private static final double PLAYER_BASE_ATTACK_SPEED = 4.0;

    private static final Identifier DAMAGE_ID = id("tier_attack_damage");
    private static final Identifier ATTACK_SPEED_ID = id("tier_attack_speed");
    private static final Identifier REACH_ID = id("tier_reach");

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Praxis.MOD_ID, path);
    }

    @SubscribeEvent
    public static void onItemAttributes(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();

        Tier tier = ItemTiers.get(stack);
        if (tier == null) return;

        ItemCategory category = ItemCategory.of(stack);
        if (category == null) return;

        applyProtection(event, stack, category, tier);
        applyDamage(event, category, tier);
        applyAttackSpeed(event, category, tier);
        applyReach(event, category, tier);
    }

    private static void applyProtection(ItemAttributeModifierEvent event, ItemStack stack, ItemCategory category, Tier tier) {
        if (category != ItemCategory.ARMOR ) return;

        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null) return;

        double protection = TierBenefits.value(category, TierBenefit.PROTECTION, tier);
        if (protection <= 0.0) return;

        EquipmentSlot slot = equippable.slot();
        EquipmentSlotGroup group = EquipmentSlotGroup.bySlot(slot);

        if (mergeIntoBase(event, Attributes.ARMOR, group, amount -> amount + protection)) return;

        event.addModifier(
                Attributes.ARMOR,
                new AttributeModifier(id("tier_protection_" + slot.getName()), protection, AttributeModifier.Operation.ADD_VALUE),
                group);
    }

    private static void applyDamage(ItemAttributeModifierEvent event, ItemCategory category, Tier tier) {
        double bonus = TierBenefits.value(category, TierBenefit.DAMAGE, tier);
        if (bonus <= 0.0) return;

        if (mergeIntoBase(event, Attributes.ATTACK_DAMAGE, EquipmentSlotGroup.MAINHAND, amount -> amount + bonus)) return;

        event.addModifier(
                Attributes.ATTACK_DAMAGE,
                new AttributeModifier(DAMAGE_ID, bonus, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND);
    }

    private static void applyAttackSpeed(ItemAttributeModifierEvent event, ItemCategory category, Tier tier) {
        double bonus = TierBenefits.value(category, TierBenefit.ATTACK_SPEED, tier);
        if (bonus <= 0.0) return;

        boolean merged = mergeIntoBase(event, Attributes.ATTACK_SPEED, EquipmentSlotGroup.MAINHAND,
                amount -> (PLAYER_BASE_ATTACK_SPEED + amount) * (1.0 + bonus) - PLAYER_BASE_ATTACK_SPEED);
        if (merged) return;

        event.addModifier(
                Attributes.ATTACK_SPEED,
                new AttributeModifier(ATTACK_SPEED_ID, bonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL),
                EquipmentSlotGroup.MAINHAND);
    }

    private static void applyReach(ItemAttributeModifierEvent event, ItemCategory category, Tier tier) {
        double reach = TierBenefits.value(category, TierBenefit.REACH, tier);
        if (reach <= 0.0) return;

        event.addModifier(
                Attributes.ENTITY_INTERACTION_RANGE,
                new AttributeModifier(REACH_ID, reach, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND);
    }

    private static boolean mergeIntoBase(ItemAttributeModifierEvent event, Holder<Attribute> attribute,
                                         EquipmentSlotGroup slot, DoubleUnaryOperator transform) {
        ItemAttributeModifiers.Entry target = null;
        for (ItemAttributeModifiers.Entry entry : event.getModifiers()) {
            if (entry.attribute().value() == attribute.value()
                    && entry.slot() == slot
                    && entry.modifier().operation() == AttributeModifier.Operation.ADD_VALUE) {
                target = entry;
                break;
            }
        }
        if (target == null) return false;

        AttributeModifier base = target.modifier();
        AttributeModifier merged = new AttributeModifier(
                base.id(), transform.applyAsDouble(base.amount()), base.operation());
        event.replaceModifier(attribute, merged, slot);
        return true;
    }
}