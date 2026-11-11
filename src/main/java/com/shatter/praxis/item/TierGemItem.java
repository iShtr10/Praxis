package com.shatter.praxis.item;

import com.shatter.praxis.tier.Tier;
import net.minecraft.world.item.Item;

public class TierGemItem extends Item {

    private final Tier tier;

    public TierGemItem(Tier tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    public Tier getTier() {
        return tier;
    }
}