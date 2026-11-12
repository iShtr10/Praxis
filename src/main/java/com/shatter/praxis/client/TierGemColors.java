package com.shatter.praxis.client;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.registry.PraxisItems;
import com.shatter.praxis.skill.ProtectionXp;
import com.shatter.praxis.tier.Tier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID, value = Dist.CLIENT)
public class TierGemColors {

    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        for (Tier tier : Tier.values()) {
            event.register((stack, tintIndex) -> tintIndex == 0 ? tier.argb() : -1,
                    PraxisItems.tierGem(tier).get());
        }
    }
}