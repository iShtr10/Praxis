package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.registry.PraxisSkills;
import com.shatter.praxis.skill.ProtectionXp;
import com.shatter.praxis.skill.SkillManager;
import com.shatter.praxis.tier.ArmorKnowledge;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class DamageXpHandler {

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.isCreative()) return;

        if (!(event.getSource().getEntity() instanceof Enemy)) return;

        float damage = event.getHealthDamage();
        if (damage <= 0f) return;

        long milli = ProtectionXp.milliXpFor(damage);
        SkillManager.awardMilliXp(player, PraxisSkills.PROTECTION.get(), milli);
        ArmorKnowledge.award(player, milli);
    }
}
