package com.shatter.praxis.network;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class PlayerSounds {

    private static final float KNOWLEDGE_VOLUME = 0.5f;
    private static final float LEVEL_UP_VOLUME = 0.75f;
    private static final float ERROR_VOLUME = 0.6f;

    private PlayerSounds() {}

    public static void knowledgeTransferred(ServerPlayer player) {
        play(player, SoundEvents.EXPERIENCE_ORB_PICKUP, KNOWLEDGE_VOLUME, 1.0f);
    }

    public static void levelUp(ServerPlayer player) {
        play(player, SoundEvents.PLAYER_LEVELUP, LEVEL_UP_VOLUME, 1.0f);
    }

    public static void notEnoughKnowledge(ServerPlayer player) {
        play(player, SoundEvents.CRAFTER_FAIL, ERROR_VOLUME, 1.0f);
    }

    private static void play(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        player.connection.send(new ClientboundSoundPacket(
                BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), SoundSource.PLAYERS,
                player.getX(), player.getY(), player.getZ(),
                volume, pitch, player.getRandom().nextLong()));
    }
}