package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.network.AchievementLogoPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Random;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class AchievementLogoSyncHandler {

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        Random random = new Random(player.level().getSeed());
        PacketDistributor.sendToPlayer(player,
                new AchievementLogoPayload(random.nextInt(7) + 1, random.nextInt(7) + 1));
    }
}