package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.registry.PraxisSkills;
import com.shatter.praxis.skill.EnchanterXp;
import com.shatter.praxis.skill.EnchantmentRequirement;
import com.shatter.praxis.skill.SkillManager;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEnchantItemEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class EnchanterHandler {

    @SubscribeEvent
    public static void onItemEnchanted(PlayerEnchantItemEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.isCreative() || player.isSpectator()) return;
        if (!(player.containerMenu instanceof EnchantmentRequirement menu)) return;

        long milli = EnchanterXp.milliXpFor(menu.praxis$getRequiredLevel());
        if (milli > 0) {
            SkillManager.awardMilliXp(player, PraxisSkills.ENCHANTER.get(), milli);
        }
    }
}