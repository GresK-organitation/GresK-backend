package com.gresk.modules.ticket.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

public record PurchaseTicketResponse(
        UUID id,
        UUID eventId,
        @Schema(example = "PURCHASED") String status,
        String qrCode,
        Instant purchasedAt,
        @Schema(description = "SIMULATED si no se ha cobrado dinero de verdad, LIVE si sí") String paymentMode) {}
