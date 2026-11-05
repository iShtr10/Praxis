package com.shatter.praxis.skill;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;

public final class FoodHealContext {

    private static Player current;

    private FoodHealContext() {}

    public static void begin(Player player) {
        if (player instanceof ServerPlayer) current = player;
    }

    public static void end(Player player) {
        if (player == current) current = null;
    }

    public static boolean isFoodHeal(LivingEntity entity) {
        return entity == current;
    }
}