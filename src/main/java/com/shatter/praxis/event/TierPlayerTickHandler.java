package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.tier.TierBenefit;
import com.shatter.praxis.tier.TierBenefits;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class TierPlayerTickHandler {

    private static final String SHIELD_HANDLED_TAG = "praxis_shield_handled";
    private static final String RIPTIDE_BOOSTED_TAG = "praxis_riptide_boosted";
    private static final int VANILLA_SHIELD_COOLDOWN = 100;
    private static final float FRESH_COOLDOWN_PERCENT = 0.9F;

    @SubscribeEvent
    public static void onPlayerTickPre(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        CompoundTag data = player.getPersistentData();

        if (!player.isAutoSpinAttack()) {
            if (data.getBoolean(RIPTIDE_BOOSTED_TAG)) {
                data.putBoolean(RIPTIDE_BOOSTED_TAG, false);
            }
            return;
        }
        if (data.getBoolean(RIPTIDE_BOOSTED_TAG)) return;
        data.putBoolean(RIPTIDE_BOOSTED_TAG, true);

        double boost = Math.max(
                TierBenefits.value(player.getMainHandItem(), TierBenefit.RIPTIDE_BOOST),
                TierBenefits.value(player.getOffhandItem(), TierBenefit.RIPTIDE_BOOST));
        if (boost <= 0.0) return;

        player.setDeltaMovement(player.getDeltaMovement().scale(1.0 + boost));
    }

    @SubscribeEvent
    public static void onPlayerTickPost(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        handleShield(player, player.getMainHandItem());
        handleShield(player, player.getOffhandItem());
    }

    private static void handleShield(ServerPlayer player, ItemStack stack) {
        double reduction = TierBenefits.value(stack, TierBenefit.SHIELD_COOLDOWN_REDUCTION);
        if (reduction <= 0.0) return;

        ItemCooldowns cooldowns = player.getCooldowns();
        Item item = stack.getItem();
        CompoundTag data = player.getPersistentData();

        if (!cooldowns.isOnCooldown(item)) {
            if (data.getBoolean(SHIELD_HANDLED_TAG)) {
                data.putBoolean(SHIELD_HANDLED_TAG, false);
            }
            return;
        }
        if (data.getBoolean(SHIELD_HANDLED_TAG)) return;
        data.putBoolean(SHIELD_HANDLED_TAG, true);

        if (cooldowns.getCooldownPercent(item, 0.0F) < FRESH_COOLDOWN_PERCENT) return;

        int ticks = Math.max(1, (int) Math.round(VANILLA_SHIELD_COOLDOWN * (1.0 - reduction)));
        cooldowns.addCooldown(item, ticks);
    }
}