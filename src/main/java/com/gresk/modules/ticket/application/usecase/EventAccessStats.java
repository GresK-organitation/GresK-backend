package com.gresk.modules.ticket.application.usecase;

import java.time.Instant;
import java.util.List;

/** Estado de acceso en puerta de un evento. */
public record EventAccessStats(
        String eventId,
        int capacity,
        int sold,
        int scanned,
        Instant now,
        List<Slot> slots,
        List<Scan> recent
) {
    /** Entradas escaneadas en la franja que empieza en {@code from}. */
    public record Slot(Instant from, int count) {}

    public record Scan(String ticketId, Instant at) {}
}
