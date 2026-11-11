package com.shatter.praxis.client;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.tier.ItemTiers;
import com.shatter.praxis.tier.Tier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import javax.swing.*;
import java.util.List;

@EventBusSubscriber(modid = Praxis.MOD_ID, value = Dist.CLIENT)
public class TierTooltip {

    private static final int PLACEHOLDER_KNOWLEDGE = 0;
    private static final int PLACEHOLDER_REQUIRED = 1000;

    private static final String KNOWLEDGE_KEY = "tooltip.praxis.tier_knowledge";
    private static final String MAX_KEY = "tooltip.praxis.tier_max";

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        Tier tier = ItemTiers.get(event.getItemStack());
        if (tier == null) { return; }

        List<Component> lines = event.getToolTip();
        if (lines.isEmpty()) { return; }

        lines.add(1, tier.displayName());
        lines.add(2, knowledgeLine(tier));
    }

    private static Component knowledgeLine(Tier tier) {
        if (tier.isMax()) {

            return Component.translatable(MAX_KEY)
                    .withStyle(ChatFormatting.GOLD).withStyle(ChatFormatting.BOLD);
        }

        MutableComponent line = Component.translatable(
                KNOWLEDGE_KEY, PLACEHOLDER_KNOWLEDGE, PLACEHOLDER_REQUIRED)
                .withStyle(ChatFormatting.GRAY);

        if (PLACEHOLDER_KNOWLEDGE >= PLACEHOLDER_REQUIRED) {
            line.append(Component.literal(" \u2714").withStyle(ChatFormatting.GREEN));
        }
        return line;
    }
}