package com.gresk.modules.tastemaker.application.command;

import java.util.UUID;

/** @param recommendationId la recomendación desde la que se llegó a la compra, según la app */
public record AttributePurchaseCommand(UUID recommendationId, UUID ticketId, UUID userId, UUID eventId) {}
