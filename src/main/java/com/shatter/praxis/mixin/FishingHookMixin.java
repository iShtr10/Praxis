package com.shatter.praxis.mixin;

import com.shatter.praxis.tier.TierBenefit;
import com.shatter.praxis.tier.TierBenefits;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FishingHook.class)
public abstract class FishingHookMixin {

    @Shadow
    private int nibble;

    @Shadow
    private int timeUntilLured;

    @Shadow
    private int timeUntilHooked;

    @Unique
    private boolean praxis$waitScaled;

    @Inject(method = "catchingFish", at = @At("TAIL"))
    private void praxis$tierCatchSpeed(BlockPos pos, CallbackInfo ci) {
        if (this.timeUntilLured <= 0) {
            this.praxis$waitScaled = false;
            return;
        }
        if (this.praxis$waitScaled || this.nibble > 0 || this.timeUntilHooked > 0) return;

        Player owner = ((FishingHook) (Object) this).getPlayerOwner();
        if (owner == null) return;

        double reduction = Math.max(
                TierBenefits.value(owner.getMainHandItem(), TierBenefit.CATCH_TIME_REDUCTION),
                TierBenefits.value(owner.getOffhandItem(), TierBenefit.CATCH_TIME_REDUCTION));

        this.praxis$waitScaled = true;
        if (reduction <= 0.0) return;

        this.timeUntilLured = Math.max(1, (int) Math.round(this.timeUntilLured * (1.0 - reduction)));
    }
}