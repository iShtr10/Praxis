package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.tier.TierRoller;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public final class VillagerTradeTierHandler {

    private VillagerTradeTierHandler() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onVillagerTrades(VillagerTradesEvent event) {
        for (List<VillagerTrades.ItemListing> listings : event.getTrades().values()) {
            listings.replaceAll(listing ->
                    listing instanceof TieredListing ? listing : new TieredListing(listing));
        }
    }

    private record TieredListing(VillagerTrades.ItemListing original) implements VillagerTrades.ItemListing {

        @Nullable
        @Override
        public MerchantOffer getOffer(Entity trader, RandomSource random) {
            MerchantOffer offer = original.getOffer(trader, random);
            if (offer != null && offer.getResult().getCount() == 1) {
                TierRoller.rollInto(trader.level().registryAccess(), offer.getResult(), random);
            }
            return offer;
        }
    }
}