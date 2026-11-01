package com.shatter.praxis.command.skills;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public final class SkillsCommand {

    private SkillsCommand() {}

    public static ArgumentBuilder<CommandSourceStack, ?> build() {
        return Commands.literal("skills")
                .then(ListSkillsCommand.build())
                .then(Commands.argument(SkillCommandSupport.SKILL_ARG, StringArgumentType.word())
                        .requires(source -> source.hasPermission(SkillCommandSupport.PERMISSION_LEVEL))
                        .suggests(SkillCommandSupport.SKILL_SUGGESTIONS)
                        .then(MaxSkillCommand.build())
                        .then(MinSkillCommand.build())
                        .then(ResetSkillCommand.build())
                        .then(SetSkillCommand.build())
                        .then(AddXpSkillCommand.build()));
    }
}