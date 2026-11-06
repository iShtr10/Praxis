package com.shatter.praxis.command.knowledge;

import com.mojang.brigadier.context.CommandContext;
import com.shatter.praxis.client.KnowledgeInventoryDisplay;
import com.shatter.praxis.skill.KnowledgeManager;
import com.shatter.praxis.skill.PlayerKnowledge;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.Locale;

public final class KnowledgeCommandSupport {

    public static final String VALUE_ARG = "value";

    @FunctionalInterface
    public interface KnowledgeOp {
        void apply(ServerPlayer player);
    }

    private KnowledgeCommandSupport() {}

    public static long toMilli(double value) {
        return Math.round(value * PlayerKnowledge.UNITS_PER_KNOWLEDGE);
    }

    public static String format(long milli) {
        long units = PlayerKnowledge.UNITS_PER_KNOWLEDGE;
        return (milli / units) + "." + String.format(Locale.ROOT, "%03d", milli % units);
    }

    public static int apply(CommandContext<CommandSourceStack> context, Collection<ServerPlayer> targets,
                            String description, KnowledgeOp op) {
        for (ServerPlayer player : targets) {
            op.apply(player);
        }

        MutableComponent message = Component.literal(description).withStyle(ChatFormatting.GRAY);

        if (targets.size() == 1) {
            ServerPlayer player = targets.iterator().next();
            message.append(Component.literal(" (" + player.getName().getString() + "): ")
                            .withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(format(KnowledgeManager.getMilli(player)))
                            .withStyle(ChatFormatting.GOLD));
        } else {
            message.append(Component.literal(" (" + targets.size() + " players)")
                    .withStyle(ChatFormatting.GRAY));
        }

        context.getSource().sendSuccess(() -> message, false);
        return targets.size();
    }
}