package com.shatter.praxis.tier;

import com.shatter.praxis.registry.PraxisBuffs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;

public final class KillWeapons {

    private KillWeapons() {}

    public static ItemStack find(ServerPlayer player, DamageSource source) {
        Entity direct = source.getDirectEntity();

        if (direct == player) {
            ItemStack main = player.getMainHandItem();
            return main.is(PraxisBuffs.MELEE_WEAPONS) ? main : ItemStack.EMPTY;
        }

        if (direct instanceof ThrownTrident trident) {
            ItemStack thrown = trident.getPickupItemStackOrigin();
            return thrown.is(PraxisBuffs.MELEE_WEAPONS) ? thrown : ItemStack.EMPTY;
        }

        if (direct instanceof AbstractArrow arrow && !(arrow instanceof ThrownTrident)) {
            ItemStack fired = arrow.getWeaponItem();
            if (fired == null || !fired.is(PraxisBuffs.RANGED_WEAPONS)) {
                return ItemStack.EMPTY;
            }
            for (InteractionHand hand : InteractionHand.values()) {
                ItemStack held = player.getItemInHand((hand));
                if (ItemStack.isSameItem(held, fired)) {
                    return held;
                }
            }
        }

        return ItemStack.EMPTY;
    }
}