package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.tier.ItemKnowledge;
import com.shatter.praxis.tier.ItemKnowledgeXp;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class ElytraKnowledgeHandler {

    private static final int CHECK_TICKS = 20;

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.tickCount % CHECK_TICKS != 0) return;
        if (!player.isFallFlying()) return;

        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!chest.is(Items.ELYTRA)) return;

        ItemKnowledge.awardMilli(player, chest, ItemKnowledgeXp.ELYTRA_SECOND_MILLI);
    }
}