package com.shatter.praxis.mixin;

import com.shatter.praxis.skill.FoodHealContext;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(FoodData.class)
public class FoodDataMixin {

    @Inject(method = "tick", at = @At("HEAD"))
    private void praxis$beginTick(Player player, CallbackInfo ci) {
        FoodHealContext.begin(player);
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void praxis$endTick(Player player, CallbackInfo ci) {
        FoodHealContext.end(player);
    }
}