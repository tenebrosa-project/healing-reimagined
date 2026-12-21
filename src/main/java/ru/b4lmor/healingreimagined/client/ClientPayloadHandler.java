package ru.b4lmor.healingreimagined.client;

import net.neoforged.neoforge.network.handling.IPayloadContext;
import ru.b4lmor.healingreimagined.network.NourishmentFeedbackPayload;

public final class ClientPayloadHandler {
    private ClientPayloadHandler() {
    }

    public static void handle(NourishmentFeedbackPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> PopupOverlay.add(payload.lines()));
    }
}
