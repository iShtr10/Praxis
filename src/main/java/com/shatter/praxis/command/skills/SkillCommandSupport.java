package com.shatter.praxis.command.skills;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.shatter.praxis.Praxis;
import com.shatter.praxis.registry.PraxisRegistries;
import com.shatter.praxis.skill.Skill;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

public final class SkillCommandSupport {

    public static final int PERMISSION_LEVEL = 2;

    public static final String ALL = "all";
    public static final String SKILL_ARG = "skill";

    public static final Dynamic2CommandExceptionType LEVEL_TOO_HIGH = new Dynamic2CommandExceptionType(
            (skill, max) -> Component.literal("Max level of " + skill + " is " + max));

    private static final DynamicCommandExceptionType UNKNOWN_SKILL = new DynamicCommandExceptionType(
            name -> Component.literal("unknown skill: " + name));

    public static final SuggestionProvider<CommandSourceStack> SKILL_SUGGESTIONS = (context, builder) -> {
        List<String> names = new ArrayList<>();
        names.add(ALL);
        for (ResourceLocation id : PraxisRegistries.SKILL_REGISTRY.keySet()) {
            names.add(id.getPath());
        }
        return SharedSuggestionProvider.suggest(names, builder);
    };

    public record Selection(List<Skill> skills, boolean all) {}

    @FunctionalInterface
    public interface SkillOp {
        void apply(ServerPlayer player, Skill skill);
    }

    private SkillCommandSupport() {}

    public static Selection select(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {

        String name = StringArgumentType.getString(context, SKILL_ARG);

        if (name.equalsIgnoreCase(ALL)) {
            List<Skill> skills = new ArrayList<>();
            PraxisRegistries.SKILL_REGISTRY.forEach(skills::add);
            return new Selection(skills, true);
        }

        ResourceLocation id = ResourceLocation.tryBuild(Praxis.MOD_ID, name.toLowerCase(Locale.ROOT));
        Skill skill = id == null ? null : PraxisRegistries.SKILL_REGISTRY.get(id);
        if (skill == null) {
            throw UNKNOWN_SKILL.create(name);
        }
        return new Selection(List.of(skill), false);
    }

    public static int apply(CommandContext<CommandSourceStack> context, Collection<ServerPlayer> targets, Selection selection, String description, SkillOp op) {
        for (ServerPlayer player : targets) {
            for (Skill skill : selection.skills()) {
                op.apply(player, skill);
            }
        }

        String who = targets.size() == 1
                ? targets.iterator().next().getName().getString()
                : targets.size() + " players";

        MutableComponent message = Component.literal(description + ": ").withStyle(ChatFormatting.GRAY)
                .append(selection.all()
                        ? Component.literal("all skills")
                        : selection.skills().get(0).getDisplayName())
                .append(Component.literal(" (" + who + ")").withStyle(ChatFormatting.GRAY));

        context.getSource().sendSuccess(() -> message, false);
        return targets.size() * selection.skills().size();
    }
}