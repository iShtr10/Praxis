package com.shatter.praxis.command.skills;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.shatter.praxis.registry.PraxisRegistries;
import com.shatter.praxis.skill.Skill;
import com.shatter.praxis.skill.SkillDefinition;
import com.shatter.praxis.skill.SkillManager;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import org.lwjgl.util.freetype.FreeType;

public final class ListSkillsCommand {

    private ListSkillsCommand() {}

    public static ArgumentBuilder<CommandSourceStack, ?> build() {
        return Commands.literal("list").executes(ListSkillsCommand::run);
    }

    private static int run(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayer(); // null si lo ejecuta la consola

        source.sendSuccess(() -> Component.literal(
                        "Skills (" + PraxisRegistries.SKILL_REGISTRY.size() + "):")
                .withStyle(ChatFormatting.BOLD), false);

        for (Skill skill : PraxisRegistries.SKILL_REGISTRY) {
            MutableComponent line = Component.literal(" - ").withStyle(ChatFormatting.GRAY)
                    .append(skill.getDisplayName());

            if (player != null) {
                SkillDefinition def = SkillManager.getDefinition(player, skill);
                String max = def == null ? "?" : String.valueOf(def.maxLevel());
                long next = SkillManager.getNextLevelXp(player, skill);

                line.append(Component.literal(" | ").withStyle(ChatFormatting.GRAY));

                if (SkillManager.isMaxLevel(player, skill)) {
                    line.append(Component.literal("Max").withStyle(ChatFormatting.GOLD));
                }else {
                    String xp = SkillManager.getXp(player, skill) + (next < 0 ? "" : " / " + next);
                    line.append(Component.literal("XP: " + xp).withStyle(ChatFormatting.WHITE));
                }

                line.append(Component.literal(
                        " | Level: " + SkillManager.getLevel(player, skill) + "/" + max).withStyle(ChatFormatting.GRAY));
            }

            source.sendSuccess(() -> line, false);
        }

        return PraxisRegistries.SKILL_REGISTRY.size();
    }
}