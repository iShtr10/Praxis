package com.shatter.praxis.skill;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.network.KillLimitPayload;
import com.shatter.praxis.registry.PraxisAttachments;
import com.shatter.praxis.skill.KillCounters.Counter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public final class KillTracker {

    private static final int KILL_LIMIT = 20;

    private static final long IDLE_RESET_TICKS = 20L * 60;

    private static final long PENALTY_TICKS = 20L * 60 * 4;
    private static final long PENALTY_XP = 1;

    private KillTracker() {}

    public static long adjustXp(ServerPlayer player, EntityType<?> type, long xp) {
        long now = player.level().getGameTime();
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);

        KillCounters counters = player.getData(PraxisAttachments.KILL_COUNTERS);
        Counter current = counters.get(id);

        int count = current.count();
        long penaltyUntil = current.penaltyUntil();
        long result = xp;

        if (now < penaltyUntil) {
            result = Math.min(xp, PENALTY_XP);
        } else {
            if (penaltyUntil != 0L || now - current.lastKill() > IDLE_RESET_TICKS) {
                count = 0;
                penaltyUntil = 0L;
            }
            count++;
            if (count > KILL_LIMIT) {
                penaltyUntil = now + PENALTY_TICKS;
                result = Math.min(xp, PENALTY_XP);
                PacketDistributor.sendToPlayer(player, new KillLimitPayload(id, (int) PENALTY_TICKS));
            }
        }

        counters.put(id, new Counter(count, now, penaltyUntil));
        return result;
    }

    @SubscribeEvent
    public static void onlogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        long now = player.level().getGameTime();
        player.getData(PraxisAttachments.KILL_COUNTERS).asMap().forEach((id, counter) -> {
            if (counter.penaltyUntil() > now) {
                int remaining = (int) (counter.penaltyUntil() - now);
                System.out.println("[Praxis] (servidor] reenviando penalizacion: " + id + " " + remaining);
                PacketDistributor.sendToPlayer(player, new KillLimitPayload(id, remaining));
            }
        });
    }
}

