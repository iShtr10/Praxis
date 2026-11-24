package com.shatter.praxis.client.tooltip;

import com.shatter.praxis.tier.Tier;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

public record TierTooltipDecoration(Tier tier, Part part) implements TooltipComponent {

    public enum Part {
        TOP,
        SEPARATOR
    }
}