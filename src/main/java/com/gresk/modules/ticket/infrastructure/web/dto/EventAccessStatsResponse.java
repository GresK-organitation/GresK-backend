package com.gresk.modules.ticket.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record EventAccessStatsResponse(
        UUID eventId,
        int capacity,
        int sold,
        int scanned,
        Instant now,
        @Schema(description = "Entradas escaneadas en cada cuarto de hora de las últimas tres horas") List<Slot> slots,
        @Schema(description = "Los últimos escaneos, el más reciente primero") List<Scan> recent) {

    public record Slot(Instant from, int count) {}

    public record Scan(UUID ticketId, Instant at) {}
}
