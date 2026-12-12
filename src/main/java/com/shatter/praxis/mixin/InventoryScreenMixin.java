package com.shatter.praxis.mixin;

import com.shatter.praxis.client.KnowledgeInventoryDisplay;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public class InventoryScreenMixin {

    @Inject(method = "renderBg", at = @At("HEAD"))
    private void praxis$renderKnowledgeBehind(GuiGraphics graphics, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
        KnowledgeInventoryDisplay.render((InventoryScreen) (Object) this, graphics);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void praxis$renderKnowledgeTooltip(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        KnowledgeInventoryDisplay.renderTooltip((InventoryScreen) (Object) this, graphics, mouseX, mouseY);
    }
}