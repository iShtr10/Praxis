package com.shatter.praxis.command.tiers;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.shatter.praxis.command.CommandTargets;
import com.shatter.praxis.tier.ItemTiers;
import com.shatter.praxis.tier.Tier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.Collection;

public final class SetTierCommand {

    private static final String LEVEL_ARG = "level";

    private SetTierCommand() {}

    public static ArgumentBuilder<CommandSourceStack, ?> build() {
        return Commands.literal("set")
                .then(CommandTargets.withTargets(
                        Commands.argument(LEVEL_ARG, IntegerArgumentType.integer(0, Tier.MAX_LEVEL)),
                        SetTierCommand::run));
    }

    private static int run(CommandContext<CommandSourceStack> context, Collection<ServerPlayer> targets) {
        int level = IntegerArgumentType.getInteger(context, LEVEL_ARG);
        Tier tier = level == 0 ? null : Tier.byLevel(level);
        CommandSourceStack source = context.getSource();

        int applied = 0;
        for (ServerPlayer player : targets) {
            ItemStack held = player.getMainHandItem();

            if (held.isEmpty()) {
                source.sendFailure(player.getName().copy()
                        .append(Component.literal(" no item selected in main hand")));
                continue;
            }
            if (!ItemTiers.set(held, tier)) {
                source.sendFailure(held.getHoverName().copy()
                        .append(Component.literal(" cannot have tier (tag praxis:tierable)")));
                continue;
            }
            applied++;
        }

        if (applied > 0) {
            int total = applied;
            String label = tier == null ? "0" : tier.numeral();
            source.sendSuccess(() -> Component.literal(
                    "Tier " + label + " applied to " + total + " player(s)"), true);
        }
        return applied;
    }
}