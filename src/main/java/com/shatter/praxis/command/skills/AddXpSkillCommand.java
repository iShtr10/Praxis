package com.shatter.praxis.command.skills;

import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.shatter.praxis.command.CommandTargets;
import com.shatter.praxis.skill.SkillManager;
import com.shatter.praxis.skill.XpNotifier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;

public final class AddXpSkillCommand {

    private static final String AMOUNT_ARG = "amount";

    private static final long MAX_XP_ARG = 1_000_000_000L;

    private AddXpSkillCommand() {}

    public static ArgumentBuilder<CommandSourceStack, ?> build() {
        return Commands.literal("addKnowledge")
                .then(CommandTargets.withTargets(
                        Commands.argument(AMOUNT_ARG, LongArgumentType.longArg(-MAX_XP_ARG, MAX_XP_ARG)),
                        AddXpSkillCommand::run));
    }

    private static int run(CommandContext<CommandSourceStack> context,
                           Collection<ServerPlayer> targets) throws CommandSyntaxException {
        SkillCommandSupport.Selection selection = SkillCommandSupport.select(context);
        long amount = LongArgumentType.getLong(context, AMOUNT_ARG);

        String description = (amount >= 0 ? "Added " : "Removed ") + Math.abs(amount) + " Knowledge";
        return SkillCommandSupport.apply(context, targets, selection, description, (player, skill) -> {
            SkillManager.addXp(player, skill, amount);

            if (!selection.all() && amount > 0) {
                XpNotifier.show(player, skill);
            }
        });
    }
}