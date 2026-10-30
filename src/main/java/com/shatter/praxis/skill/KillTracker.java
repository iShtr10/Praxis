package com.shatter.praxis.skill;

import com.shatter.praxis.Praxis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.objectweb.asm.tree.FieldInsnNode;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public final class KillTracker {

    private static final int KILL_LIMIT = 25;

    private static final long IDLE_RESET_TICKS = 20L * 60;

    private static final long PENALTY_TICKS = 20L * 60 * 4;
    private static final long PENALTY_XP = 1;

    private static final class State {
        int count;
        long lastKill;
        long penaltyUntil;
    }

    private static final Map<UUID, Map<ResourceLocation, State>> STATES = new HashMap<>();

    private KillTracker() {}

    public static long adjustXp(ServerPlayer player, EntityType<?> type, long xp) {
        long now = player.level().getGameTime();
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        State state = STATES
                .computeIfAbsent(player.getUUID(), uuid -> new HashMap<>())
                .computeIfAbsent(id, key -> new State());

        long result = xp;

        if (now < state.penaltyUntil) {
            result = Math.min(xp, PENALTY_XP);
        } else {
            if (state.penaltyUntil != 0L || now - state.lastKill > IDLE_RESET_TICKS) {
                state.count = 0;
                state.penaltyUntil = 0L;
            }
            state.count++;
            if (state.count > KILL_LIMIT) {
                state.penaltyUntil = now + PENALTY_TICKS;
                result = Math.min(xp, PENALTY_XP);
            }
        }

        state.lastKill = now;
        return result;
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        STATES.clear();
    }
}

