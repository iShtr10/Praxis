package com.shatter.praxis.item;

import com.shatter.praxis.tier.Tier;
import net.minecraft.world.item.Item;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class TierGemItem extends Item {

    private final Tier tier;

    public TierGemItem(Tier tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    public Tier getTier() {
        return tier;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {

        Tier previous = tier.previous();

        if (previous == null) {
            lines.add(Component.translatable("tooltip.praxis.tier_gem.use_untiered")
                    .withStyle(ChatFormatting.GRAY));
        } else {
            lines.add(Component.translatable("tooltip.praxis.tier_gem.use", previous.displayName())
                    .withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable("tooltip.praxis.tier_gem.knowledge")
                    .withStyle(ChatFormatting.GRAY));
        }

        lines.add(Component.translatable("tooltip.praxis.tier_gem.result", tier.displayName())
                .withStyle(ChatFormatting.GRAY));
    }
}