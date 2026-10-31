package com.shatter.praxis.client;

import com.shatter.praxis.network.KillLimitPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ClientPayloadHandler {

    private ClientPayloadHandler() {}

    public static void handleKillLimit(KillLimitPayload payload, IPayloadContext context) {
        KillLimitHud.start(payload.entityType(), payload.remainingTicks());
    }
}