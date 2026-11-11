package com.shatter.praxis.command.tiers;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.shatter.praxis.tier.ItemTiers;
import com.shatter.praxis.tier.Tier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class SetTierCommand {

    private static final String LEVEL_ARG = "level";

    private SetTierCommand() {}

    public static ArgumentBuilder<CommandSourceStack, ?> build() {
        return Commands.literal("set")
                .then(Commands.argument(LEVEL_ARG, IntegerArgumentType.integer(0, Tier.MAX_LEVEL))
                        .executes(SetTierCommand::run));
    }

    private static int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        int level = IntegerArgumentType.getInteger(context, LEVEL_ARG);
        Tier tier = level == 0 ? null : Tier.byLevel(level);

        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException(); // solo jugadores, solo uno mismo

        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            source.sendFailure(Component.literal("No item selected in main hand"));
            return 0;
        }
        if (!ItemTiers.set(held, tier)) {
            source.sendFailure(held.getHoverName().copy()
                    .append(Component.literal(" cannot have tier (tag praxis:tierable)")));
            return 0;
        }

        String label = tier == null ? "0" : tier.numeral();
        source.sendSuccess(() -> Component.literal("Tier " + label + " applied to ")
                .append(held.getHoverName()), true);
        return 1;
    }
}