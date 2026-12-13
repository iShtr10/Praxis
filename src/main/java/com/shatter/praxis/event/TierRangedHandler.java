package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.tier.TierBenefit;
import com.shatter.praxis.tier.TierBenefits;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class TierRangedHandler {

    private static final String USE_CARRY_TAG = "praxis_use_carry";
    private static final double MAX_REDUCTION = 0.9;

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onArrowJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) return;
        if (!(event.getEntity() instanceof AbstractArrow arrow)) return;

        ItemStack weapon = arrow.getWeaponItem();
        if (weapon == null) return;

        double boost = TierBenefits.value(weapon, TierBenefit.ARROW_SPEED);
        if (boost <= 0.0) return;

        arrow.setDeltaMovement(arrow.getDeltaMovement().scale(1.0 + boost));
    }

    @SubscribeEvent
    public static void onUseStart(LivingEntityUseItemEvent.Start event) {
        if (!(event.getEntity() instanceof Player player)) return;
        player.getPersistentData().putFloat(USE_CARRY_TAG, 0.0F);
    }

    @SubscribeEvent
    public static void onUseTick(LivingEntityUseItemEvent.Tick event) {
        if (!(event.getEntity() instanceof Player player)) return;

        ItemStack stack = event.getItem();
        double reduction = TierBenefits.value(stack, TierBenefit.CHARGE_TIME_REDUCTION)
                + TierBenefits.value(stack, TierBenefit.RELOAD_TIME_REDUCTION);
        if (reduction <= 0.0) return;

        reduction = Math.min(reduction, MAX_REDUCTION);
        float rate = (float) (reduction / (1.0 - reduction));

        CompoundTag data = player.getPersistentData();
        float carry = data.getFloatOr(USE_CARRY_TAG, 0.0F) + rate;
        int extra = (int) carry;
        data.putFloat(USE_CARRY_TAG, carry - extra);

        if (extra > 0) {
            event.setDuration(event.getDuration() - extra);
        }
    }
}