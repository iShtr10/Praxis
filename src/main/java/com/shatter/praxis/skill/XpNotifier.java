package com.shatter.praxis.skill;

import com.shatter.praxis.network.PlayerSounds;
import com.shatter.praxis.network.ServerPayloadHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

public final class XpNotifier {

    private XpNotifier() {}

    public static void showLevelUp(ServerPlayer player, Skill skill) {
        int level = SkillManager.getLevel(player, skill);

        MutableComponent message = Component.translatable("message.praxis.level_up",
                skill.getDisplayName(), level)
                .withStyle(ChatFormatting.GRAY);

        if (SkillManager.isMaxLevel(player, skill)) {
            message.append(Component.literal(" | ").withStyle(ChatFormatting.GRAY))
                    .append(Component.translatable("skill.praxis.max_level")
                            .withStyle(ChatFormatting.GOLD));
        }

        player.displayClientMessage(message, true);
        PlayerSounds.levelUp(player);
    }
}