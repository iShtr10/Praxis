package com.shatter.praxis.network;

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
        play(player, SoundEvents.EXPERIENCE_ORB_PICKUP, KNOWLEDGE_VOLUME);
    }

    public static void levelUp(ServerPlayer player) {
        play(player, SoundEvents.PLAYER_LEVELUP, LEVEL_UP_VOLUME);
    }

    public static void notEnoughKnowledge(ServerPlayer player) {
        play(player, SoundEvents.CRAFTER_FAIL, ERROR_VOLUME);
    }

    private static void play(ServerPlayer player, SoundEvent sound, float volume) {
        player.playNotifySound(sound, SoundSource.PLAYERS, volume, 1.0f);
    }
}