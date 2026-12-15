package com.shatter.praxis.network;

import com.shatter.praxis.registry.PraxisRegistries;
import com.shatter.praxis.skill.KnowledgeManager;
import com.shatter.praxis.skill.Skill;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ServerPayloadHandler {

    private static final SoundEvent SUCCESS_SOUND = SoundEvents.EXPERIENCE_ORB_PICKUP;
    private static final float SUCCESS_VOLUME = 0.5f;
    private static final float SUCCESS_PITCH = 1.0f;

    private static final SoundEvent ERROR_SOUND = SoundEvents.CRAFTER_FAIL;
    private static final float ERROR_VOLUME = 0.6f;
    private static final float ERROR_PITCH = 1.0f;

    private ServerPayloadHandler() {}

    public static void handlerTransferKnowledge(TransferKnowledgePayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;

        Skill skill = PraxisRegistries.SKILL_REGISTRY.getOptional(payload.skill()).orElse(null);
        if (skill == null) return;

        KnowledgeManager.transferToSkill(player, skill, payload.amount());
    }

    public static void handleTransferItemKnowledge(TransferItemKnowledgePayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;

        AbstractContainerMenu menu = player.containerMenu;
        if (menu.containerId != payload.containerId()) return;
        if (payload.slotIndex() < 0 | payload.slotIndex() >= menu.slots.size()) return;

        Slot slot = menu.getSlot(payload.slotIndex());
        if (slot.container != player.getInventory()) return;

        ItemStack stack = slot.getItem();
        KnowledgeManager.ItemTransferResult result =
                KnowledgeManager.transferToItem(player, stack, payload.amount());

        switch (result) {
            case APPLIED -> {
                slot.setChanged();
                notifySound(player, SUCCESS_SOUND, SUCCESS_VOLUME, SUCCESS_PITCH);
            }
            case NOT_ENOUGH ->
                notifySound(player, ERROR_SOUND, ERROR_VOLUME, ERROR_PITCH);
            case INVALID -> { }
        }
    }

    private static void notifySound(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        player.connection.send(new ClientboundSoundPacket(
                BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), SoundSource.PLAYERS,
                player.getX(), player.getY(), player.getZ(),
                volume, pitch, player.getRandom().nextLong()));
    }
}