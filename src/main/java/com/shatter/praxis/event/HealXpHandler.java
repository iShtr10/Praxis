package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.buff.BuffManager;
import com.shatter.praxis.registry.PraxisBuffs;
import com.shatter.praxis.registry.PraxisSkills;
import com.shatter.praxis.skill.FoodHealContext;
import com.shatter.praxis.skill.FoodRegenTracker;
import com.shatter.praxis.skill.SkillManager;
import com.shatter.praxis.skill.VitalityXp;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class HealXpHandler {

    @SubscribeEvent
    public static void onFoodEaten(LivingEntityUseItemEvent.Finish event) {

        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        Consumable consumable = event.getItem().get(DataComponents.CONSUMABLE);
        if(consumable == null) return;

        int duration = 0;
        for (ConsumeEffect consumeEffect : consumable.onConsumeEffects()) {
            if (!(consumeEffect instanceof ApplyStatusEffectsConsumeEffect apply)) continue;
            for (MobEffectInstance effect : apply.effects()) {
                if (effect.getEffect().is(MobEffects.REGENERATION)) {
                    duration = Math.max(duration, effect.getDuration());
                }
            }
        }

        if (duration > 0 && player.hasEffect(MobEffects.REGENERATION)) {
            FoodRegenTracker.mark(player, duration);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onHeal(LivingHealEvent event) {

        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if(player.isCreative() || player.isSpectator()) return;
        if (!countsForVitality(player, event.getAmount())) return;

        float base = event.getAmount();

        float healed = Math.min(base, player.getMaxHealth() - player.getHealth());
        if (healed > 0f) {
            SkillManager.awardMilliXp(player ,PraxisSkills.VITALITY.get(), VitalityXp.milliXpFor(healed));
        }

        double bonus = BuffManager.getValue(player, PraxisBuffs.HEALTH_REGEN.get());
        if (bonus > 0.0) {
            event.setAmount((float) (base * (1.0 + bonus)));
        }
    }

    private static boolean countsForVitality(ServerPlayer player, float amount) {
        if (FoodHealContext.isFoodHeal(player)) return true;

        return amount == 1.0F
                && FoodRegenTracker.isActive(player)
                && player.hasEffect(MobEffects.REGENERATION);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        FoodRegenTracker.clear(event.getEntity().getUUID());
    }
}