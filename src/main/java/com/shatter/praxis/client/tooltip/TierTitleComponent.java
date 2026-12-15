package com.shatter.praxis.client.tooltip;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.locale.Language;
import net.minecraft.util.FormattedCharSequence;

public class TierTitleComponent implements ClientTooltipComponent {

    private final FormattedCharSequence text;

    public TierTitleComponent(TierTooltipTitle data) {
        this.text = Language.getInstance().getVisualOrder(data.text());
    }

    @Override
    public int getHeight(Font font) {
        return 10;
    }

    @Override
    public int getWidth(Font font) {
        return font.width(this.text);
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        int offset = (width - font.width(this.text)) / 2;
        graphics.text(font, this.text, x + Math.max(0, offset), y, -1, true);
    }
}