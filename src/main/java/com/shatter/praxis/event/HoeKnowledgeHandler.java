package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.tier.ItemKnowledge;
import com.shatter.praxis.tier.ItemKnowledgeXp;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class HoeKnowledgeHandler {

    private record PendingTill(BlockPos pos, InteractionHand hand) {}

    private static final Map<UUID, PendingTill> PENDING = new HashMap<>();

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onToolModification(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!event.getItemStack().canPerformAction(ItemAbilities.HOE_DIG)) return;
        if (player.level().getBlockState(event.getPos()).is(Blocks.FARMLAND)) return;

        PENDING.put(player.getUUID(), new PendingTill(event.getPos().immutable(), event.getHand()));
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        PendingTill pending = PENDING.remove(player.getUUID());
        if (pending == null) return;
        if (!player.level().getBlockState(pending.pos()).is(Blocks.FARMLAND)) return;

        ItemKnowledge.awardXp(player, player.getItemInHand(pending.hand()), ItemKnowledgeXp.HOE_TILL_XP);
    }
}