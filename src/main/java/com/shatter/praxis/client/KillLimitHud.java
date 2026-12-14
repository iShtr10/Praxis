package com.shatter.praxis.client;

import com.shatter.praxis.Praxis;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

import java.util.*;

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

    private static final Map<Identifier, Long> ENDS = new LinkedHashMap<>();

    private static final Map<Identifier, ItemStack> ICONS = new HashMap<>();

    private record Entry(Identifier type, long seconds) {}


    private KillLimitHud() {}

    public static void start(Identifier entityType, int remainingTicks) {
        ENDS.put(entityType, System.currentTimeMillis() + remainingTicks * 50L);
    }

    public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (ENDS.isEmpty()) return;

        Minecraft mc = Minecraft.getInstance();

        long now = System.currentTimeMillis();
        List<Entry> entries = new ArrayList<>();
        Iterator<Map.Entry<Identifier, Long>> it = ENDS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Identifier, Long> e = it.next();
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

        var pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(MARGIN, top ? MARGIN : screenH - MARGIN - ICON_SIZE * scale);
        pose.scale(scale, scale);

        for (int i = 0; i < visible; i++) {
            int col = i / rows;
            int row = i % rows;
            int x = col * (cellW + CELL_GAP);
            int y = top ? row * cellH : -row * cellH;
            drawEntry(graphics, font, entries.get(i), x, y, showTime);
        }

        pose.popMatrix();
    }

    private static float snap(float scale, double guiScale) {
        return (float) (Math.max(1.0, Math.floor(scale * guiScale)) / guiScale);
    }

    private static void drawEntry(GuiGraphicsExtractor graphics, Font font, Entry entry, int x, int y, boolean showTime) {

        ItemStack icon = ICONS.computeIfAbsent(entry.type(), KillLimitHud::resolveIcon);
        graphics.item(icon, x, y);

        if (showTime) {
            String time = String.format("%d:%02d", entry.seconds() / 60, entry.seconds() % 60);
            graphics.text(font, time, x + ICON_SIZE + GAP, y + (ICON_SIZE - font.lineHeight) / 2, COLOR, true);
        }
    }

    private static ItemStack resolveIcon(Identifier type) {
        EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getValue(type);
        return SpawnEggItem.byId(entityType)
                .map(ItemStack::new)
                .orElseGet(() -> new ItemStack(Items.BARRIER));
    }

    @EventBusSubscriber(modid = Praxis.MOD_ID, value = Dist.CLIENT)
    public static class ModEvents {

        @SubscribeEvent
        public static void onRegisterLayers(RegisterGuiLayersEvent event) {
            event.registerAboveAll(
                    Identifier.fromNamespaceAndPath(Praxis.MOD_ID, "kill_limit"),
                    KillLimitHud::render);
        }

        @SubscribeEvent
        public static void onRegisterReloadListeners(AddClientReloadListenersEvent event) {
            event.addListener(Identifier.fromNamespaceAndPath(Praxis.MOD_ID, "kill_limit_icons"),
                    (ResourceManagerReloadListener) manager -> ICONS.clear());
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