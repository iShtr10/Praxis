package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.tier.TierBenefit;
import com.shatter.praxis.tier.TierBenefits;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class TierDamageHandler {

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getDirectEntity() instanceof ThrownTrident trident)) return;

        ItemStack weapon = trident.getWeaponItem();
        if (weapon == null) return;

        double bonus = TierBenefits.value(weapon, TierBenefit.DAMAGE);
        if (bonus <= 0.0) return;

        event.setAmount(event.getAmount() + (float) bonus);
    }
}