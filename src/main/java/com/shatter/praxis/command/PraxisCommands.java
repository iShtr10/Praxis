package com.shatter.praxis.command;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.command.knowledge.KnowledgeCommand;
import com.shatter.praxis.command.skills.SkillsCommand;
import com.shatter.praxis.command.tiers.TierCommand;
import net.minecraft.commands.Commands;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class PraxisCommands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("praxis")
                        .then(SkillsCommand.build())
                        .then(KnowledgeCommand.build())
                        .then(TierCommand.build()));
    }
}