package com.gresk.modules.ticket.application.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Estado de acceso en puerta de un evento. */
public record EventAccessStats(
        UUID eventId,
        int capacity,
        int sold,
        int scanned,
        Instant now,
        List<Slot> slots,
        List<Scan> recent
) {
    /** Entradas escaneadas en la franja que empieza en {@code from}. */
    public record Slot(Instant from, int count) {}

    public record Scan(UUID ticketId, Instant at) {}
}
