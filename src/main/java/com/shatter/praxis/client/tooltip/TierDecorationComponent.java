package com.shatter.praxis.client.tooltip;

import com.shatter.praxis.Praxis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.Identifier;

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

    private static final Identifier LEFT_FADE = texture("left.fade.png");
    private static final Identifier RIGHT_FADE = texture("right.fade.png");
    private static final Identifier MID_PIXEL = texture("mid.pixel.png");
    private static final Identifier TOP_CENTER = texture("top.center.png");
    private static final Identifier SEPARATOR_CENTER = texture("separator.center.png");

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(Praxis.MOD_ID, "textures/gui/tooltip/" + name);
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
    public int getHeight(Font font) {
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
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        boolean top = data.part() == TierTooltipDecoration.Part.TOP;

        Identifier center = top ? TOP_CENTER : SEPARATOR_CENTER;
        int centerWidth = top ? TOP_CENTER_WIDTH : SEPARATOR_CENTER_WIDTH;
        int centerHeight = top ? TOP_HEIGHT : LINE_HEIGHT;

        int lineY = top ? y + TOP_LINE_OFFSET : y + SEPARATOR_GAP_ABOVE;
        int centerY = top ? lineY - (TOP_HEIGHT - LINE_HEIGHT) : lineY;

        int tooltipWidth = Math.max(MIN_WIDTH, width);
        int totalWidth = top ? tooltipWidth : tooltipWidth - SEPARATOR_SHRINK;

        int middle = totalWidth - 2 * FADE_WIDTH - centerWidth;
        if (middle < 0) {
            return;
        }
        int leftMiddle = middle / 2;
        int rightMiddle = middle - leftMiddle;
        int color = data.tier().argb();

        int cursor = x + (tooltipWidth - totalWidth) / 2;

        draw(graphics, LEFT_FADE, cursor, lineY, FADE_WIDTH, LINE_HEIGHT, color);
        cursor += FADE_WIDTH;

        drawMiddle(graphics, cursor, lineY, leftMiddle, color);
        cursor += leftMiddle;

        draw(graphics, center, cursor, centerY, centerWidth, centerHeight, color);
        cursor += centerWidth;

        drawMiddle(graphics, cursor, lineY, rightMiddle, color);
        cursor += rightMiddle;

        draw(graphics, RIGHT_FADE, cursor, lineY, FADE_WIDTH, LINE_HEIGHT, color);
    }

    private static void draw(GuiGraphicsExtractor graphics, Identifier texture,
                             int x, int y, int width, int height, int color) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, width, height, width, height, color);
    }

    private static void drawMiddle(GuiGraphicsExtractor graphics, int x, int y, int width, int color) {
        if (width > 0) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, MID_PIXEL, x, y, 0, 0,
                    width, LINE_HEIGHT, 1, 1, 1, 1, color);
        }
    }
}