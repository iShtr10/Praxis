package com.shatter.praxis.command.skills;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.shatter.praxis.command.CommandTargets;
import com.shatter.praxis.skill.Skill;
import com.shatter.praxis.skill.SkillDefinition;
import com.shatter.praxis.skill.SkillManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;

public final class SetSkillCommand {

    private static final String LEVEL_ARG = "level";

    private SetSkillCommand() {}

    public static ArgumentBuilder<CommandSourceStack, ?> build() {
        return Commands.literal("set")
                .then(CommandTargets.withTargets(
                        Commands.argument(LEVEL_ARG, IntegerArgumentType.integer(0)),
                        SetSkillCommand::run));
    }

    private static int run(CommandContext<CommandSourceStack> context,
                           Collection<ServerPlayer> targets) throws CommandSyntaxException {
        SkillCommandSupport.Selection selection = SkillCommandSupport.select(context);
        int level = IntegerArgumentType.getInteger(context, LEVEL_ARG);

        if (!selection.all() && !targets.isEmpty()) {
            Skill skill = selection.skills().get(0);
            SkillDefinition def = SkillManager.getDefinition(targets.iterator().next(), skill);
            if (def != null && level > def.maxLevel()) {
                throw SkillCommandSupport.LEVEL_TOO_HIGH.create(skill.getId().getPath(), def.maxLevel());
            }
        }

        return SkillCommandSupport.apply(context, targets, selection, "Set to level " + level,
                (player, skill) -> SkillManager.setLevel(player, skill, level));
    }
}