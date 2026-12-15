package com.shatter.praxis.client;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.network.TransferItemKnowledgePayload;
import com.shatter.praxis.skill.KnowledgeManager;
import com.shatter.praxis.tier.ItemKnowledge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.Slot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = Praxis.MOD_ID, value = Dist.CLIENT)
public final class KnowledgeTransferInput {

    private KnowledgeTransferInput() {}

    @SubscribeEvent
    public static void onKeyPressed(ScreenEvent.KeyPressed.Post event) {
        KeyEvent keyEvent = event.getKeyEvent();
        if (!PraxisKeys.TRANSFER_KNOWLEDGE.matches(keyEvent)) return;
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        Slot slot = getHoveredInventorySlot(screen);
        if (slot == null) return;
        if (!ItemKnowledge.canGain(mc.level.registryAccess(), slot.getItem())) return;

        ClientPacketDistributor.sendToServer(new TransferItemKnowledgePayload(
                screen.getMenu().containerId, slot.index, amountForModifiers(keyEvent)));
        event.setCanceled(true);
    }

    @Nullable
    public static Slot getHoveredInventorySlot(AbstractContainerScreen<?> screen) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isCreative() || player.isSpectator()) return null;

        Slot slot = screen.hoveredSlot;
        if (slot == null || !slot.hasItem()) return null;
        if (slot.container != player.getInventory()) return null;
        return slot;
    }

    private static int amountForModifiers(KeyEvent keyEvent) {
        int[] amounts = KnowledgeManager.TRANSFER_AMOUNTS;
        if (keyEvent.hasShiftDown()) return KnowledgeManager.ITEM_TRANSFER_MAX;
        if (keyEvent.hasControlDown()) return amounts[0];
        return amounts[amounts.length - 1];
    }
}