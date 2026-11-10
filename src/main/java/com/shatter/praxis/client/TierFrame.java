package com.shatter.praxis.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.shatter.praxis.Praxis;
import com.shatter.praxis.tier.ItemTiers;
import com.shatter.praxis.tier.Tier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID, value = Dist.CLIENT)
public class TierFrame {

    private static final ResourceLocation FRAME =
            ResourceLocation.fromNamespaceAndPath(Praxis.MOD_ID, "textures/gui/tier.frame.png");
    private static final int SIZE = 16;

    @SubscribeEvent
    public static void onRegisterDecorations(RegisterItemDecorationsEvent event) {
        for (Item item : BuiltInRegistries.ITEM) {
            event.register(item, TierFrame::render);
        }
    }

    private static boolean render(GuiGraphics graphics, Font font, ItemStack stack, int x, int y) {
        Tier tier = ItemTiers.get(stack);
        if (tier == null) {
            return false;
        }

        int color = tier.color();
        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.setColor(r, g, b, 1f);
        graphics.blit(FRAME, x, y, 0, 0, SIZE, SIZE, SIZE, SIZE);
        graphics.setColor(1f, 1f, 1f, 1f);
        return false;
    }
}