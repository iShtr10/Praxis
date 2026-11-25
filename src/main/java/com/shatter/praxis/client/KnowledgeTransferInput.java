package com.shatter.praxis.client;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.network.TransferItemKnowledgePayload;
import com.shatter.praxis.skill.KnowledgeManager;
import com.shatter.praxis.tier.ItemKnowledge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.Slot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = Praxis.MOD_ID, value = Dist.CLIENT)
public final class KnowledgeTransferInput {

    private KnowledgeTransferInput() {}


    @SubscribeEvent
    public static void onKeyPressed(ScreenEvent.KeyPressed.Post event) {
        if (!(event.getScreen() instanceof InventoryScreen screen)) return;
        if (!PraxisKeys.TRANSFER_KNOWLEDGE.matches(event.getKeyCode(), event.getScanCode())) return;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) return;
        if (player.isCreative() || player.isSpectator()) return;

        Slot slot = screen.getSlotUnderMouse();
        if (slot == null || !slot.hasItem()) return;
        if (slot.container != player.getInventory()) return;

        if (!ItemKnowledge.canGain(mc.level.registryAccess(), slot.getItem())) return;

        PacketDistributor.sendToServer(new TransferItemKnowledgePayload(
                screen.getMenu().containerId, slot.index, amountForModifiers()));
        event.setCanceled(true);
    }

    private static int amountForModifiers() {
        int[] amounts = KnowledgeManager.TRANSFER_AMOUNTS;
        if (Screen.hasShiftDown()) return KnowledgeManager.ITEM_TRANSFER_MAX;
        if (Screen.hasControlDown()) return amounts[0];
        return amounts[amounts.length - 1];
    }
}