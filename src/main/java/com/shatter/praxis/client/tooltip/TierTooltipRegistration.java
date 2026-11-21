package com.shatter.praxis.client.tooltip;

import com.shatter.praxis.Praxis;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID, value = Dist.CLIENT)
public class TierTooltipRegistration {

    @SubscribeEvent
    public static void onRegisterTooltipcomponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(TierTooltipDecoration.class, TierDecorationComponent::new);
        event.register(TierTooltipTitle.class, TierTitleComponent::new);
    }
}