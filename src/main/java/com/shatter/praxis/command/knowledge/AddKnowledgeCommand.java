package com.shatter.praxis.command.knowledge;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.shatter.praxis.command.CommandTargets;
import com.shatter.praxis.skill.KnowledgeManager;
import com.shatter.praxis.skill.PlayerKnowledge;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;

public final class AddKnowledgeCommand {

    private AddKnowledgeCommand() {}

    public static ArgumentBuilder<CommandSourceStack, ?> build() {
        return Commands.literal("add")
                .then(CommandTargets.withTargets(
                        Commands.argument(KnowledgeCommandSupport.VALUE_ARG,
                                DoubleArgumentType.doubleArg(-PlayerKnowledge.MAX_WHOLE, PlayerKnowledge.MAX_WHOLE)),
                        AddKnowledgeCommand::run));
    }

    private static int run(CommandContext<CommandSourceStack> context,
                           Collection<ServerPlayer> targets) throws CommandSyntaxException {
        long milli = KnowledgeCommandSupport.toMilli(
                DoubleArgumentType.getDouble(context, KnowledgeCommandSupport.VALUE_ARG));

        String description = (milli >= 0 ? "Added " : "Removed ")
                + KnowledgeCommandSupport.format(Math.abs(milli)) + " Knowledge";

        return KnowledgeCommandSupport.apply(context, targets, description,
                player -> KnowledgeManager.addMilli(player, milli));
    }
}