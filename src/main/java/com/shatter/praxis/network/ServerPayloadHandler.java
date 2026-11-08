package com.shatter.praxis.network;

import com.shatter.praxis.registry.PraxisRegistries;
import com.shatter.praxis.skill.KnowledgeManager;
import com.shatter.praxis.skill.Skill;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ServerPayloadHandler {

    private ServerPayloadHandler() {}

    public static void handlerTransferKnowledge(TransferKnowledgePayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;

        Skill skill = PraxisRegistries.SKILL_REGISTRY.getOptional(payload.skill()).orElse(null);
        if (skill == null) return;

        KnowledgeManager.transferToSkill(player, skill, payload.amount());
    }
}