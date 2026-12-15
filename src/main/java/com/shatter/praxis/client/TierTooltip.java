package com.shatter.praxis.client;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.skill.KnowledgeManager;
import com.shatter.praxis.tier.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.inventory.Slot;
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

    private static final String HINT_NORMAL_KEY = "tooltip.praxis.transfer_normal";
    private static final String HINT_SMALL_KEY = "tooltip.praxis.transfer_small";
    private static final String HINT_MAX_KEY = "tooltip.praxis.transfer_max";
    private static final ChatFormatting HINT_COLOR = ChatFormatting.DARK_GRAY;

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

        for (Component hint : transferHintLines(stack)) {
            lines.add(next++, hint);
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

    private static List<Component> transferHintLines(ItemStack stack) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) { return List.of(); }
        if (!(mc.gui.screen() instanceof AbstractContainerScreen<?> screen)) { return List.of(); }

        Slot slot = KnowledgeTransferInput.getHoveredInventorySlot(screen);
        if (slot == null || !ItemStack.isSameItemSameComponents(slot.getItem(), stack)) {
            return List.of();
        }

        if (!ItemKnowledge.canGain(mc.level.registryAccess(), stack)) { return List.of(); }

        long available = KnowledgeManager.get(mc.player);
        int[] amounts = KnowledgeManager.TRANSFER_AMOUNTS;
        int big = amounts[amounts.length - 1];
        int small = amounts[0];
        Component key = PraxisKeys.TRANSFER_KNOWLEDGE.getTranslatedKeyMessage();

        List<Component> result = new ArrayList<>();
        if (available >= big) { result.add(hint(HINT_NORMAL_KEY, key, big)); }
        if (available >= small) { result.add(hint(HINT_SMALL_KEY, key, small)); }
        if (available >= 1) {
            long maxAmount = Math.min(available,
                    KnowledgeManager.itemMissingWhole(mc.level.registryAccess(), stack));
            result.add(hint(HINT_MAX_KEY, key, maxAmount));
        }

        return result;
    }

    private static Component hint(String langKey, Object... args) {
        return Component.translatable(langKey, args).withStyle(HINT_COLOR);
    }
}