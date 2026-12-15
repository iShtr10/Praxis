package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.registry.PraxisSkills;
import com.shatter.praxis.skill.CombatXp;
import com.shatter.praxis.skill.KillTracker;
import com.shatter.praxis.skill.Skill;
import com.shatter.praxis.skill.SkillManager;
import com.shatter.praxis.tier.ItemKnowledge;
import com.shatter.praxis.tier.KillWeapons;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class KillXpHandler {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Mob mob)) return;
        if (!(mob instanceof Enemy)) return;

        DamageSource source = event.getSource();
        if (!(source.getEntity() instanceof ServerPlayer player)) return;
        if (player.isCreative()) return;

        boolean byArrow = source.getDirectEntity() instanceof AbstractArrow arrow
                && !(arrow instanceof ThrownTrident);
        Skill skill = (byArrow ? PraxisSkills.ARCHERY.get() : PraxisSkills.COMBAT.get());

        if (isFromSpawner(mob)
            && SkillManager.getLevel(player, skill) >= CombatXp.SPAWNER_CUTOFF_LEVEL) {
            return;
        }

        long xp = KillTracker.adjustXp(player, mob.getType(), CombatXp.xpFor(mob));
        SkillManager.awardXp(player, skill, xp);
        ItemKnowledge.awardXp(player, KillWeapons.find(player, source), xp);
    }

    private static boolean isFromSpawner(Mob mob) {
        EntitySpawnReason type = mob.getSpawnType();
        return type == EntitySpawnReason.SPAWNER;
    }
}