package com.shatter.praxis.network;

import com.shatter.praxis.client.ClientPayloadHandler;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class PraxisNetwork {

    private static final String PROTOCOL_VERSION = "1";

    private PraxisNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playToClient(
                KillLimitPayload.TYPE,
                KillLimitPayload.STREAM_CODEC,
                ClientPayloadHandler::handleKillLimit);

        registrar.playToServer(
                TransferKnowledgePayload.TYPE,
                TransferKnowledgePayload.STREAM_CODEC,
                ServerPayloadHandler::handlerTransferKnowledge);

        registrar.playToServer(
                TransferItemKnowledgePayload.TYPE,
                TransferItemKnowledgePayload.STREAM_CODEC,
                ServerPayloadHandler::handleTransferItemKnowledge);

        registrar.playToClient(
                AchievementLogoPayload.TYPE,
                AchievementLogoPayload.STREAM_CODEC,
                ClientPayloadHandler::handleAchievementLogos);
    }
}