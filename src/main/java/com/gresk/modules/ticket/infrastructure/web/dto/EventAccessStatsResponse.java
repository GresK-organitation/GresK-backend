package com.gresk.modules.ticket.infrastructure.web.dto;

import java.util.List;

public record EventAccessStatsResponse(
        String eventId,
        int capacity,
        int sold,
        int scanned,
        String now,
        List<Slot> slots,
        List<Scan> recent
) {
    public record Slot(String from, int count) {}

    public record Scan(String ticketId, String at) {}
}
