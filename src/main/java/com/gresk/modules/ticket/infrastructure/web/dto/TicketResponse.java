package com.gresk.modules.ticket.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

public record TicketResponse(
        UUID id,
        UUID eventId,
        @Schema(example = "PURCHASED") String status,
        @Schema(description = "Contenido del QR; null si el pago no se ha completado") String qrCode,
        Instant purchasedAt,
        @Schema(description = "El concierto se ha cancelado y falta devolver el importe") boolean refundPending) {}
