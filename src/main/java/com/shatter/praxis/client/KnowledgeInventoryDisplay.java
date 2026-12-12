package com.shatter.praxis.client;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.skill.KnowledgeManager;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public final class KnowledgeInventoryDisplay {

    private static final String LANG_KEY = "gui.praxis.knowledge";
    private static final String INFO_TITLE_KEY = "gui.praxis.knowledge.info_title";
    private static final String INFO_LINE_KEY = "gui.praxis.knowledge.info.";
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

    private static int boxX(InventoryScreen screen) {
        return screen.getGuiLeft() + BOX_OFFSET_X;
    }

    private static int boxY(InventoryScreen screen) {
        return screen.getGuiTop() + screen.getYSize() + BOX_OFFSET_Y;
    }

    public static void render(InventoryScreen screen, GuiGraphics graphics) {
        renderBox(graphics, boxX(screen), boxY(screen));
    }

    public static void renderTooltip(InventoryScreen screen, GuiGraphics graphics, int mouseX, int mouseY) {
        if (isOverBox(boxX(screen), boxY(screen), mouseX, mouseY)) {
            renderTooltip(graphics, mouseX, mouseY);
        }
    }

    public static boolean isOverBox(int x, int y, double mouseX, double mouseY) {
        return mouseX >= x && mouseX < x + BOX_WIDTH && mouseY >= y &&  mouseY < y + BOX_HEIGHT;
    }

    public static void renderBox(GuiGraphics graphics, int x, int y) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        graphics.blit(BACKGROUND, x, y, 0, 0, BOX_WIDTH, BOX_HEIGHT, BOX_WIDTH, BOX_HEIGHT);

        Component number = Component.literal(String.valueOf(KnowledgeManager.get(mc.player)))
                .withColor(NUMBER_COLOR);
        Component text = Component.translatable(LANG_KEY, number).withColor(LABEL_COLOR);

        graphics.drawString(mc.font, text, x + TEXT_OFFSET_X, y + TEXT_OFFSET_Y, 0xFFFFFFFF, TEXT_SHADOW);
    }

    public static void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        Minecraft mc = Minecraft.getInstance();
        Component key = PraxisKeys.TRANSFER_KNOWLEDGE.getTranslatedKeyMessage();

        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(INFO_TITLE_KEY).withStyle(ChatFormatting.GOLD));

        for (int i = 1; I18n.exists(INFO_LINE_KEY + i); i++) {
            lines.add(Component.translatable(INFO_LINE_KEY + i, key).withStyle(ChatFormatting.GRAY));
        }

        graphics.renderComponentTooltip(mc.font, lines, mouseX, mouseY);
    }
}