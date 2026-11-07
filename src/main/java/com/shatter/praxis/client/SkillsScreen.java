package com.shatter.praxis.client;

import com.shatter.praxis.Praxis;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class SkillsScreen extends Screen {

    private static final ResourceLocation WINDOW =
            ResourceLocation.fromNamespaceAndPath(Praxis.MOD_ID, "textures/gui/window.png");

    // Marco de la ventana (el PNG es de 256x256, el marco ocupa 252x140 arriba a la izquierda)
    private static final int WINDOW_WIDTH = 252;
    private static final int WINDOW_HEIGHT = 140;
    private static final int TEXTURE_SIZE = 256;

    // Area interior, relativa a la esquina superior izquierda de la ventana
    private static final int INNER_X = 9;
    private static final int INNER_Y = 18;
    private static final int INNER_WIDTH = 234;
    private static final int INNER_HEIGHT = 113;

    // Titulo
    private static final int TITLE_X = 8;
    private static final int TITLE_Y = 6;
    private static final int TITLE_COLOR = 0x404040;

    // Boton de cerrar, debajo de la ventana
    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_GAP = 23;

    public SkillsScreen() {
        super(Component.translatable("gui.praxis.skills.title"));
    }

    private int windowX() {
        return (width - WINDOW_WIDTH) / 2;
    }

    private int windowY() {
        return (height - WINDOW_HEIGHT) / 2;
    }

    @Override
    protected void init() {
        int buttonY = Math.min(windowY() + WINDOW_HEIGHT + BUTTON_GAP, height - BUTTON_HEIGHT - 2);

        addRenderableWidget(Button.builder(
                        Component.translatable("gui.praxis.skills.close"),
                        button -> onClose())
                .bounds((width - BUTTON_WIDTH) / 2, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick); // fondo y widgets

        int x = windowX();
        int y = windowY();

        // Interior (provisorio hasta tener el fondo de calcite)
        graphics.fill(x + INNER_X, y + INNER_Y, x + INNER_X + INNER_WIDTH, y + INNER_Y + INNER_HEIGHT, 0xFF000000);

        // Marco por encima del interior
        graphics.blit(WINDOW, x, y, 0, 0, WINDOW_WIDTH, WINDOW_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);

        graphics.drawString(font, title, x + TITLE_X, y + TITLE_Y, TITLE_COLOR, false);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Volver a apretar la tecla de la pantalla la cierra
        if (PraxisKeys.OPEN_SKILLS.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}