package com.shatter.praxis.client;

import com.shatter.praxis.network.KillLimitPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ClientPayloadHandler {

    private ClientPayloadHandler() {}

    public static void handleKillLimit(KillLimitPayload payload, IPayloadContext context) {
        System.out.println("[Praxis] (cliente) recibido: " + payload.entityType() + " " + payload.remainingTicks());
        KillLimitHud.start(payload.entityType(), payload.remainingTicks());
    }
}