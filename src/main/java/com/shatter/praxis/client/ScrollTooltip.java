package com.shatter.praxis.client;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.item.TierScrollItem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;
import java.util.Optional;

@EventBusSubscriber(modid = Praxis.MOD_ID, value = Dist.CLIENT)
public class ScrollTooltip {

    private static final int WRAP_WIDTH = 200;

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (!(event.getItemStack().getItem() instanceof TierScrollItem scroll)) {
            return;
        }

        List<Component> lines = event.getToolTip();
        if (lines.isEmpty()) {
            return;
        }

        Component paragraph = Component.translatable(
                "tooltip.praxis.tier_scroll", scroll.getTier().displayName()).withStyle(ChatFormatting.GRAY);

        Minecraft mc = Minecraft.getInstance();

        if (!mc.isSameThread()) {
            lines.add(1, paragraph);
            return;
        }

        int index = 1;
        for (FormattedText part : mc.font.getSplitter().splitLines(paragraph, WRAP_WIDTH, Style.EMPTY)) {
            lines.add(index++, toComponent(part));
        }
    }

    private static Component toComponent(FormattedText text) {
        MutableComponent result = Component.empty();
        text.visit((style, string) -> {
            result.append(Component.literal(string).withStyle(style));
            return Optional.empty();
        }, Style.EMPTY);
        return result;
    }
}