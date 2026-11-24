package com.shatter.praxis.mixin;

import com.shatter.praxis.tier.TierBenefit;
import com.shatter.praxis.tier.TierBenefits;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public class ItemStackMixin {

    @Inject(method = "getMaxDamage", at=@At("RETURN"), cancellable = true)
    private void praxis$tierDurability(CallbackInfoReturnable<Integer> cir) {
        int base = cir.getReturnValueI();
        if (base <= 0) return;

        double bonus = TierBenefits.value((ItemStack) (Object) this, TierBenefit.DURABILITY);
        if (bonus <= 0.0) return;

        cir.setReturnValue((int) Math.round(base * (1.0 + bonus)));
    }
}