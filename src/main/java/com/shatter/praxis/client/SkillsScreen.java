package com.shatter.praxis.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.shatter.praxis.Praxis;
import com.shatter.praxis.buff.BuffDefinition;
import com.shatter.praxis.network.TransferKnowledgePayload;
import com.shatter.praxis.registry.PraxisRegistries;
import com.shatter.praxis.skill.KnowledgeManager;
import com.shatter.praxis.skill.PlayerKnowledge;
import com.shatter.praxis.skill.Skill;
import com.shatter.praxis.skill.SkillDefinition;
import com.shatter.praxis.skill.SkillManager;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SkillsScreen extends Screen {

    private static final Identifier WINDOW = gui("window.png");
    private static final Identifier SPRUCE_PLANK = gui("spruce_planks.png");
    private static final Identifier LOCKED_BANNER = gui("banner/banner.locked_skill.png");
    private static final Identifier BANNER_CLOTH = gui("banner/banner.fondo.png");
    private static final Identifier BANNER_WOOD = gui("banner/banner.madera.png");
    private static final Identifier BANNER_TRIM = gui("banner/banner.decoradores.png");
    private static final Identifier INFO_ICON = gui("info.button.png");
    private static final Identifier BUTTON_SPRITE = Identifier.withDefaultNamespace("widget/button");
    private static final Identifier BUTTON_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("widget/button_highlighted");
    private static final Identifier BUTTON_DISABLED_SPRITE = Identifier.withDefaultNamespace("widget/button_disabled");

    private static final int WINDOW_WIDTH = 252;
    private static final int WINDOW_HEIGHT = 145;
    private static final int TEXTURE_SIZE = 256;

    private static final int INNER_X = 9;
    private static final int INNER_Y = 18;
    private static final int INNER_WIDTH = 234;
    private static final int INNER_HEIGHT = 118;

    private static final int TILE = 16;
    private static final int[] CUT_TOP_LEFT = {2, 1};
    private static final int[] CUT_TOP_RIGHT = {3, 2, 1};
    private static final int[] CUT_BOTTOM_LEFT = {3, 2, 1};
    private static final int[] CUT_BOTTOM_RIGHT = {2, 1};

    private static final int BANNER_WIDTH = 60;
    private static final int BANNER_HEIGHT = 97;
    private static final int BANNER_GAP = 3;
    private static final int CONTENT_MARGIN_X = 10;
    private static final int CONTENT_MARGIN_Y = 10;

    private static final int WHEEL_STEP = 16;
    private static final int ARROW_STEP = 16;

    private static final int TITLE_X = 8;
    private static final int TITLE_Y = 6;
    private static final int TITLE_COLOR = 0xFF404040;

    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_GAP = 23;

    private static final String LOGO_PATH = "textures/gui/logo/";
    private static final int LOGO_SIZE = 32;
    private static final int LOGO_X = (BANNER_WIDTH - LOGO_SIZE) / 2;
    private static final int LOGO_Y = 5;

    private static final String LOCKED_MARK = "?";
    private static final int LOCKED_MARK_SIZE = LOGO_SIZE;
    private static final float LOCKED_MARK_GLYPH_HEIGHT = 7f;
    private static final int LOCKED_MARK_COLOR = 0xFFAAAAAA;
    private static final boolean LOCKED_MARK_SHADOW = false;

    private static final int TEXT_GAP = 4;
    private static final int LINE_GAP = 2;
    private static final int LEVEL_BOTTOM_MARGIN = 6;
    private static final int TEXT_MAX_WIDTH = BANNER_WIDTH - 4;

    private static final float NAME_SCALE = 0.5f;
    private static final float INFO_SCALE = 0.5f;
    private static final float LEVEL_SCALE = 0.5f;

    private static final boolean TEXT_SHADOW = true;
    private static final int NAME_COLOR = 0xFFFFFFFF;
    private static final int KNOWLEDGE_COLOR = 0xFFFFFFFF;
    private static final int LEVEL_COLOR = 0xFFFFFFFF;
    private static final int MAX_COLOR = 0xFFFFAA00;

    private static final int BUFF_TOP_GAP = 0;
    private static final float BUFF_SCALE = 0.5f;
    private static final int BUFF_COLOR = 0xFFFFFFFF;
    private static final int BUFF_VALUE_COLOR = 0xFFAA00;

    private static final int TRANSFER_BUTTON_WIDTH = 18;
    private static final int TRANSFER_BUTTON_HEIGHT = 9;
    private static final int TRANSFER_BUTTON_GAP = 2;
    private static final int TRANSFER_BUTTON_BOTTOM_GAP = 4;
    private static final float TRANSFER_TEXT_SCALE = 0.5f;
    private static final int TRANSFER_TEXT_COLOR = 0xFFFFFFFF;
    private static final int TRANSFER_TEXT_DISABLED_COLOR = 0xFFA0A0A0;

    private static final int INFO_ICON_SIZE = 8;
    private static final int INFO_ICON_MARGIN_X = 3;
    private static final int INFO_ICON_MARGIN_Y = 1;

    private static final int KNOWLEDGE_BOX_OFFSET_X = 0;
    private static final int KNOWLEDGE_BOX_OFFSET_Y = -2;

    private final Map<Skill, Identifier> logoTextures = new HashMap<>();
    private double scroll = 0.0;
    private boolean dragging = false;

    public SkillsScreen() {
        super(Component.translatable("gui.praxis.skills.title"));
    }

    private static Identifier gui(String file) {
        return Identifier.fromNamespaceAndPath(Praxis.MOD_ID, "textures/gui/" + file);
    }

    private int windowX() {
        return (width - WINDOW_WIDTH) / 2;
    }

    private int windowY() {
        return (height - WINDOW_HEIGHT) / 2;
    }

    private int knowledgeBoxX() {
        return windowX() + KNOWLEDGE_BOX_OFFSET_X;
    }

    private int knowledgeBoxY() {
        return windowY() + WINDOW_HEIGHT + KNOWLEDGE_BOX_OFFSET_Y;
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
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        Player player = Minecraft.getInstance().player;
        if (player == null) return;

        int x = windowX();
        int y = windowY();
        int innerLeft = x + INNER_X;
        int innerTop = y + INNER_Y;
        List<Skill> skills = orderedSkills(player);

        KnowledgeInventoryDisplay.renderBox(graphics, knowledgeBoxX(), knowledgeBoxY());

        renderWall(graphics, x, y);

        graphics.enableScissor(innerLeft, innerTop, innerLeft + INNER_WIDTH, innerTop + INNER_HEIGHT);
        renderBanners(graphics, player, skills, innerLeft, innerTop, mouseX, mouseY);
        graphics.disableScissor();

        graphics.blit(RenderPipelines.GUI_TEXTURED, WINDOW, x, y, 0, 0,
                WINDOW_WIDTH, WINDOW_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);

        graphics.text(font, title, x + TITLE_X, y + TITLE_Y, TITLE_COLOR, false);

        renderBannerTooltip(graphics, player, skills, innerLeft, innerTop, mouseX, mouseY);

        if (KnowledgeInventoryDisplay.isOverBox(knowledgeBoxX(), knowledgeBoxY(), mouseX, mouseY)) {
            KnowledgeInventoryDisplay.renderTooltip(graphics, mouseX, mouseY);
        }
    }

    private void renderWall(GuiGraphicsExtractor graphics, int left, int top) {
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

    private void renderBanners(GuiGraphicsExtractor graphics, Player player, List<Skill> skills,
                               int innerLeft, int innerTop, int mouseX, int mouseY) {
        for (int i = 0; i < skills.size(); i++) {
            int bx = bannerX(innerLeft, i);
            if (bx + BANNER_WIDTH <= innerLeft || bx >= innerLeft + INNER_WIDTH) continue;

            int by = innerTop + CONTENT_MARGIN_Y;
            Skill skill = skills.get(i);

            if (isDiscovered(player, skill)) {
                renderBannerLayers(graphics, skill, bx, by);
                renderBannerInfo(graphics, player, skill, bx, by);
                renderTransferButtons(graphics, player, skill, bx, by, mouseX, mouseY);
            } else {
                blitBannerLayer(graphics, LOCKED_BANNER, bx, by, -1);
                renderLockedMark(graphics, bx, by);
            }
        }
    }

    private Identifier logoTexture(Skill skill) {
        return logoTextures.computeIfAbsent(skill, s -> Identifier.fromNamespaceAndPath(
                Praxis.MOD_ID, LOGO_PATH + s.getId().getPath() + ".logo.png"));
    }

    private void renderBannerInfo(GuiGraphicsExtractor graphics, Player player, Skill skill, int bx, int by) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, logoTexture(skill), bx + LOGO_X, by + LOGO_Y,
                0, 0, LOGO_SIZE, LOGO_SIZE, LOGO_SIZE, LOGO_SIZE);
        graphics.blit(RenderPipelines.GUI_TEXTURED, INFO_ICON, infoIconX(bx), by + INFO_ICON_MARGIN_Y,
                0, 0, INFO_ICON_SIZE, INFO_ICON_SIZE, INFO_ICON_SIZE, INFO_ICON_SIZE);

        int centerX = bx + BANNER_WIDTH / 2;
        int textY = by + LOGO_Y + LOGO_SIZE + TEXT_GAP;

        drawFitted(graphics, Component.translatable(skill.getDescriptionId()).withStyle(ChatFormatting.BOLD),
                centerX, textY, NAME_COLOR, NAME_SCALE);
        textY += lineStep(NAME_SCALE);

        if (SkillManager.isMaxLevel(player, skill)) {
            drawFitted(graphics, Component.translatable("gui.praxis.skills.max"),
                    centerX, textY, MAX_COLOR, INFO_SCALE);
        } else {
            long knowledge = SkillManager.getXp(player, skill);
            long needed = SkillManager.getNextLevelXp(player, skill);

            drawFitted(graphics, Component.translatable("gui.praxis.skills.knowledge", knowledge),
                    centerX, textY, KNOWLEDGE_COLOR, INFO_SCALE);
            textY += lineStep(INFO_SCALE);
            drawFitted(graphics, Component.translatable("gui.praxis.skills.next_level", needed),
                    centerX, textY, KNOWLEDGE_COLOR, INFO_SCALE);
        }
        textY += lineStep(INFO_SCALE) + BUFF_TOP_GAP;

        renderBuffs(graphics, player, skill, centerX, textY);

        drawFitted(graphics,
                Component.translatable("gui.praxis.skills.level", SkillManager.getLevel(player, skill)),
                centerX, levelY(by), LEVEL_COLOR, LEVEL_SCALE);
    }

    private void renderLockedMark(GuiGraphicsExtractor graphics, int bx, int by) {
        Component mark = Component.literal(LOCKED_MARK);
        float scale = LOCKED_MARK_SIZE / LOCKED_MARK_GLYPH_HEIGHT;
        float width = font.width(mark) - 1;

        graphics.pose().pushMatrix();
        graphics.pose().translate(bx + BANNER_WIDTH / 2f - width * scale / 2f, by + 10 + LOGO_Y);
        graphics.pose().scale(scale, scale);
        graphics.text(font, mark, 0, 0, LOCKED_MARK_COLOR, LOCKED_MARK_SHADOW);
        graphics.pose().popMatrix();
    }

    private void drawFitted(GuiGraphicsExtractor graphics, Component text, int centerX, int y,
                            int color, float baseScale) {
        int width = font.width(text) - 1;
        float scale = baseScale;
        if (width * scale > TEXT_MAX_WIDTH) {
            scale = (float) TEXT_MAX_WIDTH / width;
        }

        float slot = font.lineHeight * baseScale;

        graphics.pose().pushMatrix();
        graphics.pose().translate(centerX - width * scale / 2f, y + (slot - font.lineHeight * scale) / 2f);
        graphics.pose().scale(scale, scale);
        graphics.text(font, text, 0, 0, color, TEXT_SHADOW);
        graphics.pose().popMatrix();
    }

    private int lineStep(float scale) {
        return Math.round(font.lineHeight * scale) + LINE_GAP;
    }

    private int levelY(int by) {
        return by + BANNER_HEIGHT - LEVEL_BOTTOM_MARGIN - Math.round(font.lineHeight * LEVEL_SCALE);
    }

    private int transferButtonY(int by) {
        return levelY(by) - TRANSFER_BUTTON_BOTTOM_GAP - TRANSFER_BUTTON_HEIGHT;
    }

    private int transferButtonX(int bx, int index) {
        int count = KnowledgeManager.TRANSFER_AMOUNTS.length;
        int total = count * TRANSFER_BUTTON_WIDTH + (count - 1) * TRANSFER_BUTTON_GAP;
        return bx + (BANNER_WIDTH - total) / 2 + index * (TRANSFER_BUTTON_WIDTH + TRANSFER_BUTTON_GAP);
    }

    private boolean canTransfer(Player player, Skill skill, int amount) {
        return !SkillManager.isMaxLevel(player, skill)
                && KnowledgeManager.getMilli(player) >= (long) amount * PlayerKnowledge.UNITS_PER_KNOWLEDGE;
    }

    private boolean isOverButton(double mouseX, double mouseY, int x, int y) {
        return mouseX >= x && mouseX < x + TRANSFER_BUTTON_WIDTH
                && mouseY >= y && mouseY < y + TRANSFER_BUTTON_HEIGHT;
    }

    private void renderTransferButtons(GuiGraphicsExtractor graphics, Player player, Skill skill,
                                       int bx, int by, int mouseX, int mouseY) {
        int y = transferButtonY(by);

        for (int k = 0; k < KnowledgeManager.TRANSFER_AMOUNTS.length; k++) {
            int amount = KnowledgeManager.TRANSFER_AMOUNTS[k];
            int x = transferButtonX(bx, k);
            boolean enabled = canTransfer(player, skill, amount);
            boolean hovered = enabled && isInsideInner(mouseX, mouseY) && isOverButton(mouseX, mouseY, x, y);

            Identifier sprite = !enabled ? BUTTON_DISABLED_SPRITE
                    : hovered ? BUTTON_HIGHLIGHTED_SPRITE : BUTTON_SPRITE;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y,
                    TRANSFER_BUTTON_WIDTH, TRANSFER_BUTTON_HEIGHT);

            int textY = y + (TRANSFER_BUTTON_HEIGHT - Math.round(font.lineHeight * TRANSFER_TEXT_SCALE)) / 2;
            drawFitted(graphics, Component.translatable("gui.praxis.skills.transfer", amount),
                    x + TRANSFER_BUTTON_WIDTH / 2, textY,
                    enabled ? TRANSFER_TEXT_COLOR : TRANSFER_TEXT_DISABLED_COLOR, TRANSFER_TEXT_SCALE);
        }
    }

    private boolean clickTransferButton(double mouseX, double mouseY) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return false;

        int innerLeft = windowX() + INNER_X;
        int by = windowY() + INNER_Y + CONTENT_MARGIN_Y;
        int y = transferButtonY(by);
        List<Skill> skills = orderedSkills(player);

        for (int i = 0; i < skills.size(); i++) {
            Skill skill = skills.get(i);
            if (!isDiscovered(player, skill)) continue;

            int bx = bannerX(innerLeft, i);
            for (int k = 0; k < KnowledgeManager.TRANSFER_AMOUNTS.length; k++) {
                int amount = KnowledgeManager.TRANSFER_AMOUNTS[k];
                if (!isOverButton(mouseX, mouseY, transferButtonX(bx, k), y)) continue;
                if (!canTransfer(player, skill, amount)) return false;

                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                ClientPacketDistributor.sendToServer(new TransferKnowledgePayload(skill.getId(), amount));
                return true;
            }
        }
        return false;
    }

    private void renderBannerTooltip(GuiGraphicsExtractor graphics, Player player, List<Skill> skills,
                                     int innerLeft, int innerTop, int mouseX, int mouseY) {
        if (dragging || !isInsideInner(mouseX, mouseY)) return;

        int bannerTop = innerTop + CONTENT_MARGIN_Y;
        if (mouseY < bannerTop || mouseY >= bannerTop + BANNER_HEIGHT) return;

        for (int i = 0; i < skills.size(); i++) {
            int bx = bannerX(innerLeft, i);
            if (mouseX < bx || mouseX >= bx + BANNER_WIDTH) continue;

            Skill skill = skills.get(i);

            if (!isDiscovered(player, skill)) {
                graphics.setTooltipForNextFrame(font,
                        Component.translatable("gui.praxis.skills.locked"), mouseX, mouseY);
                return;
            }

            if (isOverInfoIcon(mouseX, mouseY, bx, bannerTop)) {
                graphics.setComponentTooltipForNextFrame(font, infoLines(skill), mouseX, mouseY);
            }
            return;
        }
    }

    private int infoIconX(int bx) {
        return bx + BANNER_WIDTH - INFO_ICON_SIZE - INFO_ICON_MARGIN_X;
    }

    private boolean isOverInfoIcon(double mouseX, double mouseY, int bx, int by) {
        int x = infoIconX(bx);
        int y = by + INFO_ICON_MARGIN_Y;
        return mouseX >= x && mouseX < x + INFO_ICON_SIZE
                && mouseY >= y && mouseY < y + INFO_ICON_SIZE;
    }

    private List<Component> infoLines(Skill skill) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("gui.praxis.skills.info_title").withStyle(ChatFormatting.GOLD));

        for (int i = 1; Language.getInstance().has(skill.getDescriptionId() + ".info." + i); i++) {
            lines.add(Component.translatable(skill.getDescriptionId() + ".info." + i)
                    .withStyle(ChatFormatting.GRAY));
        }
        return lines;
    }

    private void drawWallClipped(GuiGraphicsExtractor graphics, int left, int top,
                                 int x0, int y0, int x1, int y1) {
        int offset = Math.floorMod((int) Math.round(scroll), TILE);
        int startY = top + ((y0 - top) / TILE) * TILE;

        graphics.enableScissor(x0, y0, x1, y1);
        for (int tx = left - offset; tx < x1; tx += TILE) {
            for (int ty = startY; ty < y1; ty += TILE) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, SPRUCE_PLANK, tx, ty, 0, 0, TILE, TILE, TILE, TILE);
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
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;

        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && isInsideInner(event.x(), event.y())) {
            if (clickTransferButton(event.x(), event.y())) return true;
            dragging = true;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            scrollBy(-dragX);
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) dragging = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (PraxisKeys.OPEN_SKILLS.matches(event)) {
            onClose();
            return true;
        }
        if (event.key() == InputConstants.KEY_LEFT) {
            scrollBy(-ARROW_STEP);
            return true;
        }
        if (event.key() == InputConstants.KEY_RIGHT) {
            scrollBy(ARROW_STEP);
            return true;
        }
        return super.keyPressed(event);
    }

    private void renderBuffs(GuiGraphicsExtractor graphics, Player player, Skill skill, int centerX, int textY) {
        SkillDefinition def = SkillManager.getDefinition(player, skill);
        if (def == null) return;

        int level = SkillManager.getLevel(player, skill);
        for (BuffDefinition entry : def.buffs()) {
            double value = entry.valueAt(level);
            if (value <= 0.0) continue;

            drawFitted(graphics, buffText(entry, value), centerX, textY, BUFF_COLOR, BUFF_SCALE);
            textY += lineStep(BUFF_SCALE);
        }
    }

    private Component buffText(BuffDefinition entry, double value) {
        Component amount = Component.literal(BuffDisplay.format(entry.buff(), value))
                .withStyle(Style.EMPTY.withBold(true).withColor(BUFF_VALUE_COLOR));
        return Component.translatable(Util.makeDescriptionId("buff", entry.buff()), amount);
    }

    private void renderBannerLayers(GuiGraphicsExtractor graphics, Skill skill, int bx, int by) {
        blitBannerLayer(graphics, BANNER_CLOTH, bx, by, 0xFF000000 | skill.getColor());
        blitBannerLayer(graphics, BANNER_WOOD, bx, by, -1);
        blitBannerLayer(graphics, BANNER_TRIM, bx, by, 0xFF000000 | skill.getSecondaryColor());
    }

    private void blitBannerLayer(GuiGraphicsExtractor graphics, Identifier texture, int bx, int by, int color) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, bx, by, 0, 0,
                BANNER_WIDTH, BANNER_HEIGHT, BANNER_WIDTH, BANNER_HEIGHT, color);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}