package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.registry.PraxisAttachments;
import com.shatter.praxis.registry.PraxisSkills;
import com.shatter.praxis.skill.ExplorationData;
import com.shatter.praxis.skill.ExplorationXp;
import com.shatter.praxis.skill.SkillManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class ExplorationHandler {

    private static final Map<UUID, Long> LAST_CELL = new HashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.tickCount % ExplorationXp.CHECK_TICKS != 0) return;

        ExplorationData data = player.getData(PraxisAttachments.EXPLORATION_DATA);
        long totalCm = ExplorationXp.totalDistanceCm(player);

        if (player.isCreative() || player.isSpectator()) {
            data.setLastTotalCm(totalCm);
            return;
        }

        checkBiome(player, data);
        checkDistance(player, data, totalCm);
    }

    private static void checkBiome(ServerPlayer player, ExplorationData data) {
        BlockPos pos = player.blockPosition();
        long cell = BlockPos.asLong(pos.getX() >> 2, pos.getY() >> 2, pos.getZ() >> 2);

        Long previous = LAST_CELL.put(player.getUUID(), cell);
        if (previous != null && previous == cell) return;

        Holder<Biome> biome = player.level().getBiome(pos);
        biome.unwrapKey().ifPresent(key -> {
            if (data.addBiome(key.identifier())) {
                SkillManager.awardXp(player, PraxisSkills.EXPLORATION.get(),
                        ExplorationXp.biomeXp(biome));
            }
        });
    }

    private static void checkDistance(ServerPlayer player, ExplorationData data, long totalCm) {

        if (!data.hasLastTotal()) {
            data.setLastTotalCm((totalCm));
            return;
        }

        long delta = Math.max(0L, totalCm - data.getLastTotalCm());
        data.setLastTotalCm(totalCm);

        long pending = data.getPendingCm() + Math.min(delta, ExplorationXp.MAX_CM_PER_CHECK);
        long units = pending / ExplorationXp.CM_PER_100_M;
        data.setPendingCm(pending % ExplorationXp.CM_PER_100_M);

        if (units > 0) {
            SkillManager.awardXp(player, PraxisSkills.EXPLORATION.get(),
                    units * ExplorationXp.XP_PER_100_M);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        LAST_CELL.remove(event.getEntity().getUUID());
    }
}
