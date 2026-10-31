package com.shatter.praxis.command.skills;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.shatter.praxis.command.CommandTargets;
import com.shatter.praxis.skill.SkillManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;

public final class MinSkillCommand {

    private MinSkillCommand() {}

    public static ArgumentBuilder<CommandSourceStack, ?> build() {
        return CommandTargets.withTargets(Commands.literal("min"), MinSkillCommand::run);
    }

    private static int run(CommandContext<CommandSourceStack> context,
                           Collection<ServerPlayer> targets) throws CommandSyntaxException {
        // Nivel 0: deja la XP en 0 pero conserva los decimales acumulados (ver reset)
        return SkillCommandSupport.apply(context, targets, SkillCommandSupport.select(context),
                "Set to level 0", (player, skill) -> SkillManager.setXp(player, skill, 0L));
    }
}