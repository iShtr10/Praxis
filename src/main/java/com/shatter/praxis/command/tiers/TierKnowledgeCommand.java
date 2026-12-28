package com.shatter.praxis.command.tiers;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.shatter.praxis.advancement.PraxisAdvancements;
import com.shatter.praxis.tier.ItemKnowledge;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class TierKnowledgeCommand {

    private static final String AMOUNT_ARG = "amount";
    private static final int MAX_AMOUNT = 100_000_000;

    private TierKnowledgeCommand() {}

    public static ArgumentBuilder<CommandSourceStack, ?> build() {
        return Commands.literal("knowledge")
                .then(Commands.literal("set")
                        .then(Commands.argument(AMOUNT_ARG, IntegerArgumentType.integer(0, MAX_AMOUNT))
                                .executes(context -> apply(context, false))))
                .then(Commands.literal("add")
                        .then(Commands.argument(AMOUNT_ARG, IntegerArgumentType.integer(1, MAX_AMOUNT))
                                .executes(context -> apply(context, true))));
    }

    private static int apply(CommandContext<CommandSourceStack> context, boolean additive)
            throws CommandSyntaxException {
        int amount = IntegerArgumentType.getInteger(context, AMOUNT_ARG);

        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException(); // solo uno mismo
        ItemStack held = player.getMainHandItem();
        RegistryAccess access = player.level().registryAccess();

        if (held.isEmpty()) {
            source.sendFailure(Component.literal("No item selected in main hand"));
            return 0;
        }

        long required = ItemKnowledge.requiredWhole(access, held);
        if (required <= 0) {
            source.sendFailure(held.getHoverName().copy()
                    .append(Component.literal(" cannot gain Knowledge (needs Tier I to VI)")));
            return 0;
        }

        long base = additive ? ItemKnowledge.getMilli(held) : 0L;
        ItemKnowledge.setMilli(access, held,
                base + (long) amount * ItemKnowledge.UNITS_PER_KNOWLEDGE);
        PraxisAdvancements.checkItemKnowledge(player, held);

        long current = ItemKnowledge.getWhole(held);
        source.sendSuccess(() -> Component.literal("Knowledge: " + current + " / " + required), true);
        return 1;
    }
}