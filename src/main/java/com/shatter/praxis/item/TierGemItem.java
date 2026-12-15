package com.shatter.praxis.item;

import com.shatter.praxis.tier.Tier;
import net.minecraft.world.item.Item;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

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
    public Component getName(ItemStack stack) {
        return Component.translatable("item.praxis.tier_gem", tier.displayNameBold());
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {

        Tier previous = tier.previous();

        if (previous == null) {
            lines.accept(Component.translatable("tooltip.praxis.tier_gem.use_untiered")
                    .withStyle(ChatFormatting.GRAY));
        } else {
            lines.accept(Component.translatable("tooltip.praxis.tier_gem.use", previous.displayName())
                    .withStyle(ChatFormatting.GRAY));
            lines.accept(Component.translatable("tooltip.praxis.tier_gem.knowledge")
                    .withStyle(ChatFormatting.GRAY));
        }

        lines.accept(Component.translatable("tooltip.praxis.tier_gem.result", tier.displayName())
                .withStyle(ChatFormatting.GRAY));
    }
}