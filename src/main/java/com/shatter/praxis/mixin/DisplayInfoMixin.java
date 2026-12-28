package com.shatter.praxis.mixin;

import com.shatter.praxis.client.AchievementLogos;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.world.item.ItemStackTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DisplayInfo.class)
public abstract class DisplayInfoMixin {

    @Inject(method = "icon", at = @At("HEAD"), cancellable = true)
    private void praxis$icon(CallbackInfoReturnable<ItemStackTemplate> cir) {
        ItemStackTemplate icon = AchievementLogos.iconFor(((DisplayInfo) (Object) this).description());
        if (icon != null) {
            cir.setReturnValue(icon);
        }
    }
}