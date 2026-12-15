package com.shatter.praxis.item;

import com.shatter.praxis.tier.Tier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;

import java.awt.*;

public class TierScrollItem extends Item {

    private final Tier tier;

    public TierScrollItem(Tier tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    public Tier getTier() {
        return tier;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.praxis.tier_scroll", tier.displayNameBold());
    }
}