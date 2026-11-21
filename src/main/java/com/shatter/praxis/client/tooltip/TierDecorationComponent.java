package com.shatter.praxis.client.tooltip;

import com.mojang.blaze3d.systems.RenderSystem;
import com.shatter.praxis.Praxis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.ResourceLocation;

public class TierDecorationComponent implements ClientTooltipComponent {

    public static final int MIN_WIDTH = 83;

    private static final int FADE_WIDTH = 20;
    private static final int TOP_CENTER_WIDTH = 19;
    private static final int TOP_HEIGHT = 8;
    private static final int SEPARATOR_CENTER_WIDTH = 13;
    private static final int LINE_HEIGHT = 1;

    private static final int SEPARATOR_GAP_ABOVE = 0;
    private static final int SEPARATOR_GAP_BELOW = 1;
    private static final int SEPARATOR_SHRINK = 20;

    private static final int TOP_LINE_OFFSET = -1;
    private static final int TOP_RESERVED_HEIGHT = 0;

    private static final ResourceLocation LEFT_FADE = texture("left.fade.png");
    private static final ResourceLocation RIGHT_FADE = texture("right.fade.png");
    private static final ResourceLocation MID_PIXEL = texture("mid.pixel.png");
    private static final ResourceLocation TOP_CENTER = texture("top.center.png");
    private static final ResourceLocation SEPARATOR_CENTER = texture("separator.center.png");

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(Praxis.MOD_ID, "textures/gui/tooltip/" + name);
    }

    private static int tooltipWidth = MIN_WIDTH;

    public static void setTooltipWidth(int width) {
        tooltipWidth = Math.max(MIN_WIDTH, width);
    }
    public static int getTooltipWidth() {
        return tooltipWidth;
    }

    private final TierTooltipDecoration data;
    public TierDecorationComponent(TierTooltipDecoration data) {
        this.data = data;
    }

    @Override
    public int getHeight() {
        if (data.part() == TierTooltipDecoration.Part.TOP) {
            return TOP_RESERVED_HEIGHT;
        }
        return SEPARATOR_GAP_ABOVE + LINE_HEIGHT + SEPARATOR_GAP_BELOW;
    }

    @Override
    public int getWidth(Font font) {
        return MIN_WIDTH;
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
        boolean top = data.part() == TierTooltipDecoration.Part.TOP;

        ResourceLocation center = top ? TOP_CENTER : SEPARATOR_CENTER;
        int centerWidth = top ? TOP_CENTER_WIDTH : SEPARATOR_CENTER_WIDTH;
        int centerHeight = top ? TOP_HEIGHT : LINE_HEIGHT;

        int lineY = top ? y + TOP_LINE_OFFSET : y + SEPARATOR_GAP_ABOVE;
        int centerY = top ? lineY - (TOP_HEIGHT - LINE_HEIGHT) : lineY;

        int totalWidth = top ? tooltipWidth : tooltipWidth - SEPARATOR_SHRINK;

        int middle = totalWidth - 2 * FADE_WIDTH - centerWidth;
        if (middle < 0) {
            return;
        }
        int leftMiddle = middle / 2;
        int rightMiddle = middle - leftMiddle;

        int color = data.tier().color();
        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.setColor(r, g, b, 1f);

        int cursor = x + (tooltipWidth - totalWidth) / 2;

        graphics.blit(LEFT_FADE, cursor, lineY, 0, 0, FADE_WIDTH, LINE_HEIGHT, FADE_WIDTH, LINE_HEIGHT);
        cursor += FADE_WIDTH;

        drawMiddle(graphics, cursor, lineY, leftMiddle);
        cursor += leftMiddle;

        graphics.blit(center, cursor, centerY, 0, 0, centerWidth, centerHeight, centerWidth, centerHeight);
        cursor += centerWidth;

        drawMiddle(graphics, cursor, lineY, rightMiddle);
        cursor += rightMiddle;

        graphics.blit(RIGHT_FADE, cursor, lineY, 0, 0, FADE_WIDTH, LINE_HEIGHT, FADE_WIDTH, LINE_HEIGHT);

        graphics.setColor(1f, 1f, 1f, 1f);
    }

    private static void drawMiddle(GuiGraphics graphics, int x, int y, int width) {
        if (width > 0) {
            graphics.blit(MID_PIXEL, x, y, width, LINE_HEIGHT, 0, 0, 1, 1, 1, 1);
        }
    }
}