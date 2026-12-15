package com.shatter.praxis.client;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.skill.KnowledgeManager;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public final class KnowledgeInventoryDisplay {

    private static final String LANG_KEY = "gui.praxis.knowledge";
    private static final String INFO_TITLE_KEY = "gui.praxis.knowledge.info_title";
    private static final String INFO_LINE_KEY = "gui.praxis.knowledge.info.";
    private static final Identifier BACKGROUND =
            Identifier.fromNamespaceAndPath(Praxis.MOD_ID, "textures/gui/knowledge.background.png");

    private static final int BOX_OFFSET_X = 0;
    private static final int BOX_OFFSET_Y = -2;
    private static final int TEXT_OFFSET_X = 4;
    private static final int TEXT_OFFSET_Y = 3;
    private static final int BOX_WIDTH = 106;
    private static final int BOX_HEIGHT = 15;

    private static final int LABEL_COLOR = 0xFFAA00;
    private static final int NUMBER_COLOR = 0xFFFFFF;
    private static final boolean TEXT_SHADOW = true;

    private KnowledgeInventoryDisplay() {}

    private static int boxX(InventoryScreen screen) {
        return screen.leftPos + BOX_OFFSET_X;
    }

    private static int boxY(InventoryScreen screen) {
        return screen.topPos + screen.imageHeight + BOX_OFFSET_Y;
    }

    public static void render(InventoryScreen screen, GuiGraphicsExtractor graphics) {
        int x = boxX(screen);
        int panelBottom = screen.topPos + screen.imageHeight;

        graphics.enableScissor(x, panelBottom, x + BOX_WIDTH, boxY(screen) + BOX_HEIGHT);
        renderBox(graphics, x, boxY(screen));
        graphics.disableScissor();
    }

    public static void renderTooltip(InventoryScreen screen, GuiGraphicsExtractor graphics,
                                     int mouseX, int mouseY) {
        if (isOverBox(boxX(screen), boxY(screen), mouseX, mouseY)) {
            renderTooltip(graphics, mouseX, mouseY);
        }
    }

    public static boolean isOverBox(int x, int y, double mouseX, double mouseY) {
        return mouseX >= x && mouseX < x + BOX_WIDTH && mouseY >= y && mouseY < y + BOX_HEIGHT;
    }

    public static void renderBox(GuiGraphicsExtractor graphics, int x, int y) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y, 0, 0,
                BOX_WIDTH, BOX_HEIGHT, BOX_WIDTH, BOX_HEIGHT);

        Component number = Component.literal(String.valueOf(KnowledgeManager.get(mc.player)))
                .withColor(NUMBER_COLOR);
        Component text = Component.translatable(LANG_KEY, number).withColor(LABEL_COLOR);

        graphics.text(mc.font, text, x + TEXT_OFFSET_X, y + TEXT_OFFSET_Y, -1, TEXT_SHADOW);
    }

    public static void renderTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        Minecraft mc = Minecraft.getInstance();
        Component key = PraxisKeys.TRANSFER_KNOWLEDGE.getTranslatedKeyMessage();

        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(INFO_TITLE_KEY).withStyle(ChatFormatting.GOLD));

        for (int i = 1; Language.getInstance().has(INFO_LINE_KEY + i); i++) {
            lines.add(Component.translatable(INFO_LINE_KEY + i, key).withStyle(ChatFormatting.GRAY));
        }

        graphics.setComponentTooltipForNextFrame(mc.font, lines, mouseX, mouseY);
    }
}