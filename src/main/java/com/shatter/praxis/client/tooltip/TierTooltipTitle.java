package com.shatter.praxis.client.tooltip;

import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

public record TierTooltipTitle(FormattedText text) implements TooltipComponent {
}