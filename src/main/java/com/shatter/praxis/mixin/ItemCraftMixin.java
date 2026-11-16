package com.shatter.praxis.mixin;

import com.shatter.praxis.tier.TierRoller;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Item.class)
public class ItemCraftMixin {

    @Inject(method = "onCraftedBy", at = @At("HEAD"))
    private void praxis$rollOnPlayerCraft(ItemStack stack, Level level, Player player, CallbackInfo ci) {
        praxis$roll(stack, level);
    }

    @Inject(method = "onCraftedPostProcess", at = @At("HEAD"))
    private void praxis$rollOnCrafterOutput(ItemStack stack, Level level, CallbackInfo ci) {
        praxis$roll(stack, level);
    }

    private static void praxis$roll(ItemStack stack, Level level) {
        if (level.isClientSide() || stack.getCount() != 1) {
            return;
        }
        TierRoller.rollInto(level.registryAccess(), stack, level.getRandom());
    }
}