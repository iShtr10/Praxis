package com.shatter.praxis.client.tooltip;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.locale.Language;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix4f;

public class TierTitleComponent implements ClientTooltipComponent {

    private final FormattedCharSequence text;

    public TierTitleComponent(TierTooltipTitle data) {
        this.text = Language.getInstance().getVisualOrder(data.text());
    }

    @Override
    public int getHeight() {
        return 10;
    }

    @Override
    public int getWidth(Font font) {
        return font.width(this.text);
    }

    @Override
    public void renderText(Font font, int x, int y, Matrix4f matrix, MultiBufferSource.BufferSource buffer) {
        int offset = (TierDecorationComponent.getTooltipWidth() - font.width(this.text)) / 2;
        font.drawInBatch(this.text, (float) (x + Math.max(0, offset)), (float) y, -1, true,
            matrix, buffer, Font.DisplayMode.NORMAL, 0, 15728880);
    }
}