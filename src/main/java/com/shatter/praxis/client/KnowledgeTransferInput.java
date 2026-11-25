package com.shatter.praxis.client;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.network.TransferItemKnowledgePayload;
import com.shatter.praxis.skill.KnowledgeManager;
import com.shatter.praxis.tier.ItemKnowledge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.Slot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = Praxis.MOD_ID, value = Dist.CLIENT)
public final class KnowledgeTransferInput {

    private KnowledgeTransferInput() {}

    @SubscribeEvent
    public static void onKeyPressed(ScreenEvent.KeyPressed.Post event) {
        if (!PraxisKeys.TRANSFER_KNOWLEDGE.matches(event.getKeyCode(), event.getScanCode())) return;

        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) return;

        Slot hovered = screen.getSlotUnderMouse();

        Slot slot = getHoveredInventorySlot(screen);
        if (slot == null) return;

        boolean canGain = ItemKnowledge.canGain(mc.level.registryAccess(), slot.getItem());

        if (!canGain) return;

        int amount = amountForModifiers();
        PacketDistributor.sendToServer(new TransferItemKnowledgePayload(
                screen.getMenu().containerId, slot.index, amount));
        event.setCanceled(true);
    }

    @Nullable
    public static Slot getHoveredInventorySlot(AbstractContainerScreen<?> screen) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isCreative() || player.isSpectator()) return null;

        Slot slot = screen.getSlotUnderMouse();
        if (slot == null | !slot.hasItem()) return null;
        if (slot.container != player.getInventory()) return null;
        return slot;
    }

    private static int amountForModifiers() {
        int[] amounts = KnowledgeManager.TRANSFER_AMOUNTS;
        if (Screen.hasShiftDown()) return KnowledgeManager.ITEM_TRANSFER_MAX;
        if (Screen.hasControlDown()) return amounts[0];
        return amounts[amounts.length - 1];
    }
}