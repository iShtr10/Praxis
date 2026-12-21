package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.registry.PraxisAttachments;
import com.shatter.praxis.registry.PraxisSkills;
import com.shatter.praxis.skill.SkillManager;
import com.shatter.praxis.skill.SwimmingData;
import com.shatter.praxis.skill.SwimmingXp;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class SwimmingHandler {

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.tickCount % SwimmingXp.CHECK_TICKS != 0) return;

        SwimmingData data = player.getData(PraxisAttachments.SWIMMING_DATA);
        long totalCm = SwimmingXp.totalDistanceCm(player);

        if (player.isCreative() || player.isSpectator()) {
            data.setLastTotalCm(totalCm);
            return;
        }

        if (!data.hasLastTotal()) {
            data.setLastTotalCm(totalCm);
            return;
        }

        long delta = Math.max(0L, totalCm - data.getLastTotalCm());
        data.setLastTotalCm(totalCm);

        long pending = data.getPendingCm() + Math.min(delta, SwimmingXp.MAX_CM_PER_CHECK);
        long units = pending / SwimmingXp.CM_PER_50_M;
        data.setPendingCm(pending % SwimmingXp.CM_PER_50_M);

        if (units > 0) {
            SkillManager.awardXp(player, PraxisSkills.SWIMMING.get(),
                    units * SwimmingXp.XP_PER_50_M);
        }
    }
}