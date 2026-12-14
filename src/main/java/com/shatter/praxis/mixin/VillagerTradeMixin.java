package com.shatter.praxis.mixin;

import com.shatter.praxis.tier.TierRoller;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.storage.loot.LootContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VillagerTrade.class)
public class VillagerTradeMixin {

    @Inject(method = "getOffer", at = @At("RETURN"))
    private void praxis$rollTradeTier(LootContext context, CallbackInfoReturnable<MerchantOffer> cir) {
        MerchantOffer offer = cir.getReturnValue();
        if (offer == null || offer.getResult().getCount() != 1) return;

        TierRoller.rollInto(context.getLevel().registryAccess(), offer.getResult(), context.getRandom());
    }
}