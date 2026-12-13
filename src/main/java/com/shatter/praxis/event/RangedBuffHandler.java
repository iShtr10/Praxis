package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.buff.BuffManager;
import com.shatter.praxis.buff.RangedBuff;
import com.shatter.praxis.registry.PraxisBuffs;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class RangedBuffHandler {

    private static final String LAUNCH_SPEED_TAG = "praxis_launch_speed";

    private static final float FULL_DRAW_SPEED = 3.0F;

    @SubscribeEvent
    public static void onArrowJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) return;
        if (!(event.getEntity() instanceof AbstractArrow arrow)) return;
        if (!(arrow.getOwner() instanceof ServerPlayer)) return;

        CompoundTag data = arrow.getPersistentData();
        if (!data.contains(LAUNCH_SPEED_TAG)) {
            data.putFloat(LAUNCH_SPEED_TAG, (float) arrow.getDeltaMovement().length());
        }
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        if (!(source.getDirectEntity() instanceof AbstractArrow arrow)) return;
        if (!(source.getEntity() instanceof ServerPlayer player)) return;

        RangedBuff damageBuff = PraxisBuffs.ARROW_DAMAGE.get();
        RangedBuff penetrationBuff = PraxisBuffs.ARMOR_PENETRATION.get();

        double damage = damageBuff.appliesTo(arrow) ? BuffManager.getValue(player, damageBuff) : 0.0;
        double penetration = penetrationBuff.appliesTo(arrow) ? BuffManager.getValue(player, penetrationBuff) : 0.0;

        if (damage > 0.0) {
            event.setAmount(event.getAmount() + (float) (damage * drawScale(arrow)));
        }

        if (penetration > 0.0) {
            float keep = 1.0F - (float) Math.min(penetration, 1.0);
            event.getContainer().addModifier(DamageContainer.Reduction.ARMOR,
                    (container, reduction) -> reduction * keep);
        }
    }

    private static float drawScale(AbstractArrow arrow) {
        CompoundTag data = arrow.getPersistentData();
        if (!data.contains(LAUNCH_SPEED_TAG)) return 1.0F;
        return Mth.clamp(data.getFloatOr(LAUNCH_SPEED_TAG, 0.0F) / FULL_DRAW_SPEED, 0.0F, 1.0F);
    }
}