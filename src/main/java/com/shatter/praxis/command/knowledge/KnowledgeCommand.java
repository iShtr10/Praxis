package com.shatter.praxis.command.knowledge;

import com.shatter.praxis.command.skills.SkillCommandSupport;
import com.mojang.brigadier.builder.ArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public final class KnowledgeCommand {

    private KnowledgeCommand() {}

    public static ArgumentBuilder<CommandSourceStack, ?> build() {
        return Commands.literal("knowledge")
                .requires(source -> source.hasPermission(SkillCommandSupport.PERMISSION_LEVEL))
                .then(SetKnowledgeCommand.build())
                .then(AddKnowledgeCommand.build())
                .then(ResetKnowledgeCommand.build());
    }
}