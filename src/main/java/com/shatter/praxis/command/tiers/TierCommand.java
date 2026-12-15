package com.shatter.praxis.command.tiers;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.shatter.praxis.command.skills.SkillCommandSupport;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public final class TierCommand {

    private TierCommand() {}

    public static ArgumentBuilder<CommandSourceStack, ?> build() {
        return Commands.literal("tier")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(SetTierCommand.build())
                .then(TierKnowledgeCommand.build());
    }
}