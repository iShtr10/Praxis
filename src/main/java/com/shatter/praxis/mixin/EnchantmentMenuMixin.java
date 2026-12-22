package com.shatter.praxis.mixin;

import com.shatter.praxis.skill.EnchantmentRequirement;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.EnchantmentMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentMenu.class)
public class EnchantmentMenuMixin implements EnchantmentRequirement {

    @Shadow @Final public int[] costs;

    @Unique
    private int praxis$requiredLevel;

    @Inject(method = "clickMenuButton", at = @At("HEAD"))
    private void praxis$storeRequiredLevel(Player player, int buttonId, CallbackInfoReturnable<Boolean> cir) {
        if (buttonId >= 0 && buttonId < costs.length) {
            praxis$requiredLevel = costs[buttonId];
        }
    }

    @Override
    public int praxis$getRequiredLevel() {
        return praxis$requiredLevel;
    }
}