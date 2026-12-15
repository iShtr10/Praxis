package com.shatter.praxis.mixin;

import com.shatter.praxis.client.KnowledgeInventoryDisplay;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public class InventoryScreenMixin {

    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void praxis$renderKnowledge(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                                        float partialTick, CallbackInfo ci) {
        InventoryScreen screen = (InventoryScreen) (Object) this;
        KnowledgeInventoryDisplay.render(screen, graphics);
        KnowledgeInventoryDisplay.renderTooltip(screen, graphics, mouseX, mouseY);
    }
}