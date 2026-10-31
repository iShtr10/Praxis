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

    public static final Dynamic2CommandExceptionType UNKNOWWN_SKILL = new Dynamic2CommandExceptionType(
            name -> Component.iteral("Inknown skill: " + name));
}