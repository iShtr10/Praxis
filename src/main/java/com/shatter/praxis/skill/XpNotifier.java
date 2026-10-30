package com.shatter.praxis.skill;

import com.shatter.praxis.Praxis;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public final class XpNotifier {

    // Ticks minimos entre 2 mensajes de la misma skill (20 ticks = 1 segundo)
    private static final long COOLDOWN_TICKS = 20;

    // Ultimo tick en que se mostro el mensaje, por jugador y por skill
    private static final Map<UUID, Map<ResourceLocation, Long>> LAST_SHOWN = new HashMap<>();

    private XpNotifier() {}

    public static void show(ServerPlayer player, Skill skill) {
        long now = player.level().getGameTime();
        Map<ResourceLocation, Long> shown =
                LAST_SHOWN.computeIfAbsent(player.getUUID(), id -> new HashMap<>());

        Long last = shown.get(skill.getId());
        if (last != null && now - last < COOLDOWN_TICKS) return;
        shown.put(skill.getId(), now);

        MutableComponent message = Component.translatable("message.praxis.xp",
                skill.getDisplayName(),
                SkillManager.getXp(player, skill),
                SkillManager.getLevel(player, skill))
                .withStyle(ChatFormatting.GRAY);

        if (SkillManager.isMaxLevel(player, skill)) {

            message.append(Component.literal(" | ").withStyle(ChatFormatting.GRAY))
                    .append(Component.translatable("skill.praxis.max_level")
                            .withStyle(ChatFormatting.GOLD));
        }

        player.displayClientMessage(message, true);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        LAST_SHOWN.remove(event.getEntity().getUUID());
    }
}