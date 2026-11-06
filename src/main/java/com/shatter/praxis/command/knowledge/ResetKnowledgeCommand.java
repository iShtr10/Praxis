package com.shatter.praxis.command.knowledge;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.shatter.praxis.command.CommandTargets;
import com.shatter.praxis.skill.KnowledgeManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;

public final class ResetKnowledgeCommand {

    private ResetKnowledgeCommand() {}

    public static ArgumentBuilder<CommandSourceStack, ?> build() {
        return CommandTargets.withTargets(Commands.literal("reset"), ResetKnowledgeCommand::run);
    }

    private static int run(CommandContext<CommandSourceStack> context,
                           Collection<ServerPlayer> targets) throws CommandSyntaxException {
        return KnowledgeCommandSupport.apply(context, targets, "Knowledge reset",
                player -> KnowledgeManager.setMilli(player, 0L));
    }
}