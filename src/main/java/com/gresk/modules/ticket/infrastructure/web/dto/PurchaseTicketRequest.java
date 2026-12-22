package com.gresk.modules.ticket.infrastructure.web.dto;

import com.gresk.modules.ticket.application.command.PurchaseTicketCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record PurchaseTicketRequest(
        @NotNull UUID eventId,
        @Schema(description = "Recomendación que llevó a la compra, si la hubo") UUID recommendationId) {

    public PurchaseTicketCommand toCommand(UUID userId) {
        return new PurchaseTicketCommand(userId, eventId, recommendationId);
    }
}
