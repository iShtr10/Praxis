package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.tier.ItemCategory;
import com.shatter.praxis.tier.ItemTiers;
import com.shatter.praxis.tier.Tier;
import com.shatter.praxis.tier.TierBenefit;
import com.shatter.praxis.tier.TierBenefits;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import org.w3c.dom.Attr;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class TierAttributeHandler {

    private static final ResourceLocation DAMAGE_ID = id("tier_attack_damage");
    private static final ResourceLocation ATACK_SPEED_ID = id("tier_atack_speed");
    private static final ResourceLocation REACH_ID = id("tier_reach");

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Praxis.MOD_ID, path);
    }

    @SubscribeEvent
    public static void onItemAttributes(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();

        Tier tier = ItemTiers.get(stack);
        if (tier == null) return;

        ItemCategory category = ItemCategory.of(stack);
        if (category == null) return;

        addProtection(event, stack, category, tier);

        addMainHand(event, category, tier, TierBenefit.DAMAGE,
                Attributes.ATTACK_DAMAGE, DAMAGE_ID, AttributeModifier.Operation.ADD_VALUE);
        addMainHand(event, category, tier, TierBenefit.ATTACK_SPEED,
                Attributes.ATTACK_SPEED, ATACK_SPEED_ID, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addMainHand(event, category, tier, TierBenefit.REACH,
                Attributes.ENTITY_INTERACTION_RANGE, REACH_ID, AttributeModifier.Operation.ADD_VALUE);
    }

    private static void addProtection(ItemAttributeModifierEvent event, ItemStack stack, ItemCategory category, Tier tier) {

        if (category != ItemCategory.ARMOR || !(stack.getItem() instanceof ArmorItem armor)) return;

        double protection = TierBenefits.value(category, TierBenefit.PROTECTION, tier);
        if (protection <= 0.0) return;

        EquipmentSlot slot = armor.getEquipmentSlot();
        event.addModifier(
                Attributes.ARMOR,
                new AttributeModifier(id("tier_protection_" + slot.getName()), protection, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.bySlot(slot));
    }

    private static void addMainHand(ItemAttributeModifierEvent event, ItemCategory category, Tier tier,
                                    TierBenefit benefit, Holder<Attribute> attribute,
                                    ResourceLocation id, AttributeModifier.Operation operation) {
        double value = TierBenefits.value(category, benefit, tier);
        if (value <= 0.0) return;

        event.addModifier(attribute, new AttributeModifier(id, value, operation), EquipmentSlotGroup.MAINHAND);
    }
}