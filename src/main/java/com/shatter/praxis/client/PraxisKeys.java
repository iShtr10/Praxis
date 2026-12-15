package com.shatter.praxis.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.shatter.praxis.Praxis;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

public final class PraxisKeys {

    private static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath(Praxis.MOD_ID, "main"));

    public static final KeyMapping OPEN_SKILLS = new KeyMapping(
            "key.praxis.open_skills",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_H,
            CATEGORY);

    public static final KeyMapping TRANSFER_KNOWLEDGE = new KeyMapping(
            "key.praxis.transfer_knowledge",
            KeyConflictContext.GUI,
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_K,
            CATEGORY);

    private PraxisKeys() {}

    @EventBusSubscriber(modid = Praxis.MOD_ID, value = Dist.CLIENT)
    public static class ModEvents {

        @SubscribeEvent
        public static void onRegisterKeys(RegisterKeyMappingsEvent event) {

            event.registerCategory(CATEGORY);
            event.register(OPEN_SKILLS);
            event.register(TRANSFER_KNOWLEDGE);
        }
    }

    @EventBusSubscriber(modid = Praxis.MOD_ID, value = Dist.CLIENT)
    public static class GameEvents {

        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {

            Minecraft mc = Minecraft.getInstance();

            while (OPEN_SKILLS.consumeClick()) {
                if (mc.player != null && mc.gui.screen() == null) {
                    mc.gui.setScreen(new SkillsScreen());
                }
            }
        }
    }
}