package com.shatter.praxis.client.tooltip;

import com.mojang.datafixers.util.Either;
import com.shatter.praxis.Praxis;
import com.shatter.praxis.tier.ItemTiers;
import com.shatter.praxis.tier.Tier;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;

import java.util.List;
import java.util.Optional;

@EventBusSubscriber(modid = Praxis.MOD_ID, value = Dist.CLIENT)
public class TierTooltipDecorator {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onGatherComponents(RenderTooltipEvent.GatherComponents event) {
        Tier tier = ItemTiers.get(event.getItemStack());
        if (tier == null) {
            return;
        }

        List<Either<FormattedText, TooltipComponent>> elements = event.getTooltipElements();
        if (elements.isEmpty()) {
            return;
        }

        Optional<FormattedText> name = elements.get(0).left();
        if (name.isPresent()) {
            elements.set(0, Either.right(new TierTooltipTitle((name.get()))));
        }

        elements.add(1, Either.right(new TierTooltipDecoration(tier, TierTooltipDecoration.Part.SEPARATOR)));
        elements.add(0, Either.right(new TierTooltipDecoration(tier, TierTooltipDecoration.Part.TOP)));
    }

    @SubscribeEvent
    public static void onTooltipColor(RenderTooltipEvent.Color event) {
        int width = 0;
        for (ClientTooltipComponent component : event.getComponents()) {
            width = Math.max(width, component.getWidth(event.getFont()));
        }
        TierDecorationComponent.setTooltipWidth(width);
    }
}