package com.shatter.praxis.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.shatter.praxis.Praxis;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class KillLimitHud {

    private static final int ICON_SIZE = 16;
    private static final float BASE_SCALE = 0.75f;
    private static final float MIN_SCALE = 0.5f;

    private static final int MARGIN = 2;
    private static final int GAP = 2;
    private static final int CELL_GAP = 2;
    private static final int HOTBAR_HALF = 91;
    private static final int SIDE_CLEARANCE = 30;
    private static final int BOTTOM_STRIP = 40;
    private static final int COLOR = 0xFF5555;

    private static final Map<ResourceLocation, Long> ENDS = new LinkedHashMap<>();

    private static final Map<ResourceLocation, ItemStack> ICONS = new HashMap<>();

    private record Entry(ResourceLocation type, long seconds) {}


    private KillLimitHud() {}

    public static void start(ResourceLocation entityType, int remainingTicks) {
        ENDS.put(entityType, System.currentTimeMillis() + remainingTicks * 50L);
    }

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        if (ENDS.isEmpty()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) return;

        long now = System.currentTimeMillis();
        List<Entry> entries = new ArrayList<>();
        Iterator<Map.Entry<ResourceLocation, Long>> it = ENDS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<ResourceLocation, Long> e = it.next();
            long remaining = e.getValue() - now;
            if (remaining <= 0) {
                it.remove();
                continue;
            }
            entries.add(new Entry(e.getKey(), (remaining + 999) / 1000));
        }
        if (entries.isEmpty()) return;

        Font font = mc.font;
        int screenW = graphics.guiWidth();
        int screenH = graphics.guiHeight();
        int fullW = ICON_SIZE + GAP + font.width("0:00");

        int freeW = screenW / 2 - HOTBAR_HALF - SIDE_CLEARANCE - MARGIN;

        boolean showTime = true;
        boolean top = false;
        float scale = Math.min(BASE_SCALE, freeW / (float) fullW);
        if (scale < MIN_SCALE) {
            showTime = false;
            scale = Math.min(BASE_SCALE, freeW / (float) ICON_SIZE);
        }
        if (scale < MIN_SCALE) {
            top = true;
            showTime = true;
            scale = BASE_SCALE;
            freeW = screenW - 2 * MARGIN;
        }
        scale = snap(scale, mc.getWindow().getGuiScale());

        int cellW = showTime ? fullW : ICON_SIZE;
        int cellH = ICON_SIZE + CELL_GAP;
        int availW = (int) (freeW / scale);
        int availH = (int) ((top ? screenH / 2f : BOTTOM_STRIP - MARGIN) / scale);
        int cols = Math.max(1, availW / (cellW + CELL_GAP));
        int rows = Math.max(1, availH / cellH);
        int visible = Math.min(entries.size(), cols * rows);

        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(MARGIN, top ? MARGIN : screenH - MARGIN - ICON_SIZE * scale, 0);
        pose.scale(scale, scale, 1f);

        for (int i = 0; i < visible; i++) {
            int col = i / rows;
            int row = i % rows;
            int x = col * (cellW + CELL_GAP);
            int y = top ? row * cellH : -row * cellH;
            drawEntry(graphics, font, entries.get(i), x, y, showTime);
        }

        pose.popPose();
    }

    private static float snap(float scale, double guiScale) {
        return (float) (Math.max(1.0, Math.floor(scale * guiScale)) / guiScale);
    }

    private static void drawEntry(GuiGraphics graphics, Font font, Entry entry, int x, int y, boolean showTime) {

        ItemStack icon = ICONS.computeIfAbsent(entry.type(), KillLimitHud::resolveIcon);
        graphics.renderItem(icon, x, y);

        if (showTime) {
            String time = String.format("%d:%02d", entry.seconds() / 60, entry.seconds() % 60);
            graphics.drawString(font, time, x + ICON_SIZE + GAP, y + (ICON_SIZE - font.lineHeight) / 2, COLOR, true);
        }
    }

    private static ItemStack resolveIcon(ResourceLocation type) {
        SpawnEggItem egg = SpawnEggItem.byId(BuiltInRegistries.ENTITY_TYPE.get(type));
        return new ItemStack((egg != null ? egg : Items.BARRIER));
    }

    @EventBusSubscriber(modid = Praxis.MOD_ID, value = Dist.CLIENT)
    public static class ModEvents {

        @SubscribeEvent
        public static void onRegisterLayers(RegisterGuiLayersEvent event) {
            event.registerAboveAll(
                    ResourceLocation.fromNamespaceAndPath(Praxis.MOD_ID, "kill_limit"),
                    KillLimitHud::render);
        }

        @SubscribeEvent
        public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
            event.registerReloadListener((ResourceManagerReloadListener) manager -> ICONS.clear());
        }
    }

    @EventBusSubscriber(modid = Praxis.MOD_ID, value = Dist.CLIENT)
    public static class GameEvent {

        @SubscribeEvent
        public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
            ENDS.clear();
        }
    }
}