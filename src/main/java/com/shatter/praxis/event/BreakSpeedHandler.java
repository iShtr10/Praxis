package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.buff.BreakSpeedBuff;
import com.shatter.praxis.buff.Buff;
import com.shatter.praxis.buff.BuffManager;
import com.shatter.praxis.registry.PraxisRegistries;
import com.shatter.praxis.tier.TierBenefit;
import com.shatter.praxis.tier.TierBenefits;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class BreakSpeedHandler {

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        ItemStack tool = player.getMainHandItem();
        BlockState state = event.getState();

        float speed = event.getNewSpeed();

        for (Buff buff : PraxisRegistries.BUFF_REGISTRY) {
            if (buff instanceof BreakSpeedBuff breakSpeed && breakSpeed.appliesTo(tool, state)) {
                speed *= (float) (1.0 + BuffManager.getValue(player, buff));
            }
        }

        double tierEfficiency = TierBenefits.value(tool, TierBenefit.EFFICIENCY);
        if (tierEfficiency > 0.0 && tool.getDestroySpeed(state) > 1.0F) {
            speed *= (float) (1.0 + tierEfficiency);
        }

        event.setNewSpeed(speed);
    }
}