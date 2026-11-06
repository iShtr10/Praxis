package com.shatter.praxis.client;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.skill.KnowledgeManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class KnowledgeInventoryDisplay {

    private static final String LANG_KEY = "gui.praxis.knowledge";
    private static final ResourceLocation BACKGROUND =
            ResourceLocation.fromNamespaceAndPath(Praxis.MOD_ID, "textures/gui/knowledge.background.png");

    // Posicion de la extension respecto de la esquina inferior izquierda del panel del inventario.
    // X: positivo = a la derecha, negativo = a la izquierda.
    // Y: positivo = hacia abajo, negativo = hacia arriba (por ejemplo -3 para solapar el borde).
    private static final int BOX_OFFSET_X = 0;
    private static final int BOX_OFFSET_Y = -2;

    private static final int TEXT_OFFSET_X = 4;
    private static final int TEXT_OFFSET_Y = 3;

    private static final int BOX_WIDTH = 106;
    private static final int BOX_HEIGHT = 15;

    // Colores
    private static final int LABEL_COLOR = 0xFFAA00;
    private static final int NUMBER_COLOR = 0xFFFFFF;
    private static final boolean TEXT_SHADOW = true;

    private KnowledgeInventoryDisplay() {}

    public static void render(InventoryScreen screen, GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        int x = screen.getGuiLeft() + BOX_OFFSET_X;
        int y = screen.getGuiTop() + screen.getYSize() + BOX_OFFSET_Y;

        graphics.blit(BACKGROUND, x, y, 0, 0, BOX_WIDTH, BOX_HEIGHT, BOX_WIDTH, BOX_HEIGHT);

        Component number = Component.literal(String.valueOf(KnowledgeManager.get(mc.player)))
                .withColor(NUMBER_COLOR);
        Component text = Component.translatable(LANG_KEY, number).withColor(LABEL_COLOR);

        graphics.drawString(mc.font, text, x + TEXT_OFFSET_X, y + TEXT_OFFSET_Y, 0xFFFFFFFF, TEXT_SHADOW);
    }
}