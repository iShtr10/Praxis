package com.shatter.praxis.client;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.tier.ItemTiers;
import com.shatter.praxis.tier.Tier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID, value = Dist.CLIENT)
public class TierFrame {

    private static final Identifier FRAME =
            Identifier.fromNamespaceAndPath(Praxis.MOD_ID, "textures/gui/tier.frame.png");
    private static final int SIZE = 16;

    @SubscribeEvent
    public static void onRegisterDecorations(RegisterItemDecorationsEvent event) {
        for (Item item : BuiltInRegistries.ITEM) {
            event.register(item, TierFrame::render);
        }
    }

    private static boolean render(GuiGraphicsExtractor graphics, Font font, ItemStack stack, int x, int y) {
        Tier tier = ItemTiers.get(stack);
        if (tier == null) {
            return false;
        }

        graphics.blit(RenderPipelines.GUI_TEXTURED, FRAME, x, y, 0, 0, SIZE, SIZE, SIZE, SIZE, tier.argb());
        return false;
    }
}