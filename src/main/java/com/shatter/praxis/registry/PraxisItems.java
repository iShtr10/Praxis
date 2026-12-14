package com.shatter.praxis.registry;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.item.TierGemItem;
import com.shatter.praxis.item.TierScrollItem;
import com.shatter.praxis.tier.Tier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

public class PraxisItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Praxis.MOD_ID);

    private static final Map<Tier, DeferredItem<TierGemItem>> TIER_GEMS = new EnumMap<>(Tier.class);
    private static final Map<Tier, DeferredItem<TierScrollItem>> TIER_SCROLLS = new EnumMap<>(Tier.class);

    static {
        for (Tier tier : Tier.values()) {
            TIER_GEMS.put(tier, ITEMS.registerItem("tier_gem_" + tier.level(),
                    properties -> new TierGemItem(tier, properties
                            .stacksTo(16)
                            .component(DataComponents.ITEM_NAME,
                                    Component.translatable("item.praxis.tier_gem", tier.displayNameBold())))));

            TIER_SCROLLS.put(tier, ITEMS.registerItem("tier_scroll_" + tier.level(),
                    properties -> new TierScrollItem(tier, properties
                            .stacksTo(1)
                            .component(DataComponents.ITEM_NAME,
                                    Component.translatable("item.praxis.tier_scroll", tier.displayNameBold())))));
        }
    }

    public static DeferredItem<TierGemItem> tierGem(Tier tier) {
        return TIER_GEMS.get(tier);
    }

    public static DeferredItem<TierScrollItem> tierScroll(Tier tier) { return TIER_SCROLLS.get(tier); }
}