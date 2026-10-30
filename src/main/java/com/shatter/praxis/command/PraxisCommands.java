package com.shatter.praxis.command;

import com.mojang.brigadier.context.CommandContext;
import com.shatter.praxis.Praxis;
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
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class PraxisCommands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("praxis")
                        .then(Commands.literal("skills")
                                .then(Commands.literal("list")
                                        .executes(PraxisCommands::listSkills))));
    }

    private static int listSkills(CommandContext<CommandSourceStack> context) {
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
                String xp = SkillManager.getXp(player, skill) + (next < 0 ? " (Max)" : " / " + next);

                line.append(Component.literal(
                        " | XP: " + xp
                                + " | Level: " + SkillManager.getLevel(player, skill) + "/" + max)
                        .withStyle(ChatFormatting.GRAY));
            }

            source.sendSuccess(() -> line, false);
        }

        return PraxisRegistries.SKILL_REGISTRY.size();
    }
}
