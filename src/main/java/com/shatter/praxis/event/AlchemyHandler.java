package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.registry.PraxisSkills;
import com.shatter.praxis.skill.AlchemyXp;
import com.shatter.praxis.skill.SkillManager;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.OminousBottleAmplifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class AlchemyHandler {

    @SubscribeEvent
    public static void onPotionDrunk(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.isCreative() || player.isSpectator()) return;

        long milli = milliXpFor(event.getItem());
        if (milli > 0) {
            SkillManager.awardMilliXp(player, PraxisSkills.ALCHEMY.get(), milli);
        }
    }

    private static long milliXpFor(ItemStack stack) {
        OminousBottleAmplifier ominous = stack.get(DataComponents.OMINOUS_BOTTLE_AMPLIFIER);
        if (ominous != null) {
            return AlchemyXp.milliXpForOminousBottle(ominous.value());
        }

        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        return contents == null ? 0L : AlchemyXp.milliXpFor(contents);
    }
}