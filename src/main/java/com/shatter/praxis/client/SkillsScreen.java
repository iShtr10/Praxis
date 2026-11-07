package com.shatter.praxis.client;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.registry.PraxisRegistries;
import com.shatter.praxis.skill.Skill;
import com.shatter.praxis.skill.SkillManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SkillsScreen extends Screen {

    private static final ResourceLocation WINDOW =
            ResourceLocation.fromNamespaceAndPath(Praxis.MOD_ID, "textures/gui/window.png");
    private static final ResourceLocation CALCITE =
            ResourceLocation.fromNamespaceAndPath(Praxis.MOD_ID, "textures/gui/calcite.png");
    private static final ResourceLocation LOCKED_BANNER =
            ResourceLocation.fromNamespaceAndPath(Praxis.MOD_ID, "textures/gui/banner/locked_skill.banner.png");
    private ResourceLocation bannerTexture(Skill skill) {
        // retorna -> textures/gui/banner/<id>.banner.png
        return bannerTextures.computeIfAbsent(skill, s -> ResourceLocation.fromNamespaceAndPath(
                Praxis.MOD_ID, "textures/gui/banner/" + s.getId().getPath() + ".banner.png"));
    }

    // Marco de la ventana (el PNG es de 256x256, el marco ocupa 252x140 arriba a la izquierda)
    private static final int WINDOW_WIDTH = 252;
    private static final int WINDOW_HEIGHT = 140;
    private static final int TEXTURE_SIZE = 256;

    // Area interior, relativa a la esquina superior izquierda de la ventana
    private static final int INNER_X = 9;
    private static final int INNER_Y = 18;
    private static final int INNER_WIDTH = 234;
    private static final int INNER_HEIGHT = 113;

    // Fondo de calcite
    private static final int TILE = 16;
    private static final int[] CUT_TOP_LEFT = {2, 1};
    private static final int[] CUT_TOP_RIGHT = {3, 2, 1};
    private static final int[] CUT_BOTTOM_LEFT = {3, 2, 1};
    private static final int[] CUT_BOTTOM_RIGHT = {2, 1};

    // Estandartes (se usan para calcular el ancho total del contenido)
    private static final int BANNER_WIDTH = 44;
    private static final int BANNER_HEIGHT = 92;
    private static final int BANNER_GAP = 3;
    private static final int CONTENT_MARGIN_X = 10;
    private static final int CONTENT_MARGIN_Y = 10;

    // Scroll, en pixeles de GUI
    private static final int WHEEL_STEP = 16;
    private static final int ARROW_STEP = 16;

    // Titulo
    private static final int TITLE_X = 8;
    private static final int TITLE_Y = 6;
    private static final int TITLE_COLOR = 0x404040;

    // Boton de cerrar, debajo de la ventana
    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_GAP = 23;

    private double scroll = 0.0;
    private boolean dragging = false;
    private final Map<Skill, ResourceLocation> bannerTextures = new HashMap<>();

    public SkillsScreen() {
        super(Component.translatable("gui.praxis.skills.title"));
    }

    private int windowX() {
        return (width - WINDOW_WIDTH) / 2;
    }

    private int windowY() {
        return (height - WINDOW_HEIGHT) / 2;
    }

    private int contentWidth() {
        int count = PraxisRegistries.SKILL_REGISTRY.size();
        return CONTENT_MARGIN_X * 2 + count * BANNER_WIDTH + Math.max(0, count - 1) * BANNER_GAP;
    }

    private int maxScroll() {
        return Math.max(0, contentWidth() - INNER_WIDTH);
    }

    private void scrollBy(double delta) {
        scroll = Mth.clamp(scroll + delta, 0.0, maxScroll());
    }

    private boolean isInsideInner(double mouseX, double mouseY) {
        int left = windowX() + INNER_X;
        int top = windowY() + INNER_Y;
        return mouseX >= left && mouseX < left + INNER_WIDTH
                && mouseY >= top && mouseY < top + INNER_HEIGHT;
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
        super.render(graphics, mouseX, mouseY, partialTick);

        Player player = Minecraft.getInstance().player;
        if (player == null) return;

        int x = windowX();
        int y = windowY();
        int innerLeft = x + INNER_X;
        int innerTop = y + INNER_Y;
        List<Skill> skills = orderedSkills(player);

        renderWall(graphics, x, y);

        graphics.enableScissor(innerLeft, innerTop, innerLeft + INNER_WIDTH, innerTop + INNER_HEIGHT);
        renderBanners(graphics, player, skills, innerLeft, innerTop);
        graphics.disableScissor();

        RenderSystem.enableBlend();
        graphics.blit(WINDOW, x, y, 0, 0, WINDOW_WIDTH, WINDOW_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);

        graphics.drawString(font, title, x + TITLE_X, y + TITLE_Y, TITLE_COLOR, false);

        renderBannerTooltip(graphics, player, skills, innerLeft, innerTop, mouseX, mouseY);
    }

    private void renderWall(GuiGraphics graphics, int left, int top) {
        int topRows = Math.max(CUT_TOP_LEFT.length, CUT_TOP_RIGHT.length);
        int bottomRows = Math.max(CUT_BOTTOM_LEFT.length, CUT_BOTTOM_RIGHT.length);

        drawWallClipped(graphics, left, top, left, top + topRows,
                left + WINDOW_WIDTH, top + WINDOW_HEIGHT - bottomRows);

        for (int r = 0; r < topRows; r++) {
            drawWallClipped(graphics, left, top,
                    left + cutAt(CUT_TOP_LEFT, r), top + r,
                    left + WINDOW_WIDTH - cutAt(CUT_TOP_RIGHT, r), top + r + 1);
        }

        for (int r = 0; r < bottomRows; r++) {
            int y = top + WINDOW_HEIGHT - 1 - r;
            drawWallClipped(graphics, left, top,
                    left + cutAt(CUT_BOTTOM_LEFT, r), y,
                    left + WINDOW_WIDTH - cutAt(CUT_BOTTOM_RIGHT, r), y + 1);
        }
    }

    private static int cutAt(int[] cuts, int row) {
        return row < cuts.length ? cuts[row] : 0;
    }

    private int scrollPx() {
        return (int) Math.round(scroll);
    }

    private boolean isDiscovered(Player player, Skill skill) {
        return SkillManager.getXp(player, skill) > 0L;
    }

    private List<Skill> orderedSkills(Player player) {
        List<Skill> discovered = new ArrayList<>();
        List<Skill> locked = new ArrayList<>();

        for (Skill skill : PraxisRegistries.SKILL_REGISTRY) {
            (isDiscovered(player, skill) ? discovered : locked).add(skill);
        }

        discovered.addAll(locked);
        return discovered;
    }

    private int bannerX(int innerLeft, int index) {
        return innerLeft + CONTENT_MARGIN_X + index * (BANNER_WIDTH + BANNER_GAP) - scrollPx();
    }

    private void renderBanners(GuiGraphics graphics, Player player, List<Skill> skills,
                               int innerLeft, int innerTop) {
        RenderSystem.enableBlend();

        for (int i = 0; i < skills.size(); i++) {
            int bx = bannerX(innerLeft, i);
            if (bx + BANNER_WIDTH <= innerLeft || bx >= innerLeft + INNER_WIDTH) continue; // fuera de la vista

            Skill skill = skills.get(i);
            ResourceLocation texture = isDiscovered(player, skill) ? bannerTexture(skill) : LOCKED_BANNER;

            graphics.blit(texture, bx, innerTop + CONTENT_MARGIN_Y,
                    0, 0, BANNER_WIDTH, BANNER_HEIGHT, BANNER_WIDTH, BANNER_HEIGHT);
        }
    }

    private void renderBannerTooltip(GuiGraphics graphics, Player player, List<Skill> skills,
                                     int innerLeft, int innerTop, int mouseX, int mouseY) {
        if (dragging || !isInsideInner(mouseX, mouseY)) return;

        int bannerTop = innerTop + CONTENT_MARGIN_Y;
        if (mouseY < bannerTop || mouseY >= bannerTop + BANNER_HEIGHT) return;

        for (int i = 0; i < skills.size(); i++) {
            int bx = bannerX(innerLeft, i);
            if (mouseX < bx || mouseX >= bx + BANNER_WIDTH) continue;

            Skill skill = skills.get(i);
            if (!isDiscovered(player, skill)) {
                Component text = Component.translatable("gui.praxis.skills.locked");
                graphics.renderTooltip(font, text, mouseX, mouseY);
            }
            return;
        }
    }

    private void drawWallClipped(GuiGraphics graphics, int left, int top, int x0, int y0, int x1, int y1) {
        int offset = Math.floorMod((int) Math.round(scroll), TILE);
        int startY = top + ((y0 - top) / TILE) * TILE;

        graphics.enableScissor(x0, y0, x1, y1);
        for (int tx = left - offset; tx < x1; tx += TILE) {
            for (int ty = startY; ty < y1; ty += TILE) {
                graphics.blit(CALCITE, tx, ty, 0, 0, TILE, TILE, TILE, TILE);
            }
        }
        graphics.disableScissor();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {

        scrollBy((scrollX - scrollY) * WHEEL_STEP);
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;

        if (button == 0 && isInsideInner(mouseX, mouseY)) {
            dragging = true;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging && button == 0) {
            scrollBy(-dragX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {

        if (PraxisKeys.OPEN_SKILLS.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_LEFT) {
            scrollBy(-ARROW_STEP);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_RIGHT) {
            scrollBy(ARROW_STEP);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}