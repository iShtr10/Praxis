package com.shatter.praxis.client;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.tier.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = Praxis.MOD_ID, value = Dist.CLIENT)
public class TierTooltip {

    private static final String KNOWLEDGE_KEY = "tooltip.praxis.tier_knowledge";
    private static final String MAX_KEY = "tooltip.praxis.tier_max";
    private static final String SCALE_KEY = "tooltip.praxis.benefit_scale";

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        Tier tier = ItemTiers.get(stack);
        if (tier == null) { return; }

        List<Component> lines = event.getToolTip();
        if (lines.isEmpty()) { return; }

        lines.add(1, tier.displayName());

        int next = 2;
        Component knowledge = knowledgeLine(stack, tier);
        if (knowledge != null) {
            lines.add(next++, knowledge);
        }

        for (Component benefit : benefitLines(stack, tier, event.getFlags().isAdvanced())) {
            lines.add(next++, benefit);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onItemTooltipCleanup(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (ItemTiers.get(stack) == null) { return; }

        ItemCategory category = ItemCategory.of(stack);
        if (category == null || !TierBenefits.has(category, TierBenefit.REACH)) { return; }

        String reachName = Component.translatable(
                Attributes.ENTITY_INTERACTION_RANGE.value().getDescriptionId()).getString();
        event.getToolTip().removeIf(line -> line.getString().contains(reachName));
    }

    private static List<Component> benefitLines(ItemStack stack, Tier tier, boolean advanced) {
        ItemCategory category = ItemCategory.of(stack);
        if (category == null) {
            return List.of();
        }

        List<Component> result = new ArrayList<>();
        for (TierBenefit benefit : TierBenefit.values()) {
            if (!TierBenefits.has(category, benefit)) {
                continue;
            }
            double value = TierBenefits.value(category, benefit, tier);
            result.add(Component.translatable(benefit.langKey(), benefit.format(value))
                    .withStyle(Style.EMPTY.withColor(tier.color())));
        }

        if (advanced && !result.isEmpty()) {
            long scale = Math.round(TierBenefits.scale(tier) * 100.0);
            result.add(Component.translatable(SCALE_KEY, scale).withStyle(ChatFormatting.DARK_GRAY));
        }
        return result;
    }

    private static Component knowledgeLine(ItemStack stack, Tier tier) {
        if (tier.isMax()) {
            return Component.translatable(MAX_KEY)
                    .withStyle(ChatFormatting.GOLD).withStyle(ChatFormatting.BOLD);
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return null;
        }
        RegistryAccess access = mc.level.registryAccess();

        long required = ItemKnowledge.requiredWhole(access, stack);
        if (required <= 0) {
            return null;
        }

        long current = Math.min(ItemKnowledge.getWhole(stack), required);

        MutableComponent line = Component.translatable(
                        KNOWLEDGE_KEY, current, required)
                .withStyle(ChatFormatting.GRAY);

        if (ItemKnowledge.isReady(access, stack)) {
            line.append(Component.literal(" \u2714").withStyle(ChatFormatting.GREEN));
        }
        return line;
    }
}