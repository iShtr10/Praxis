package com.shatter.praxis.command;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.List;

public final class CommandTargets {

    private CommandTargets() {}

    @FunctionalInterface
    public interface TargetedCommand {
        int run(CommandContext<CommandSourceStack> context, Collection<ServerPlayer> targets)
            throws CommandSyntaxException;
    }

    public static <T extends ArgumentBuilder<CommandSourceStack, T>> T withTargets(
            T node, TargetedCommand command) {
        node.executes(context ->
                command.run(context, List.of(context.getSource().getPlayerOrException())));
        node.then(Commands.argument("targets", EntityArgument.players())
                .executes(context ->
                        command.run(context, EntityArgument.getPlayers(context, "targets"))));

        return node;
    }
}