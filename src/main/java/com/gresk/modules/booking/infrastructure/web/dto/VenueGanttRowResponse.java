package com.gresk.modules.booking.infrastructure.web.dto;

import com.gresk.modules.booking.domain.model.BookingStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record VenueGanttRowResponse(
        @Schema(description = "`null` si el recinto no está en el catálogo") UUID venueId, String venueName, List<GanttBarResponse> bars) {

    public record GanttBarResponse(UUID bookingId, String artistName, Instant start, Instant end, BookingStatus status) {}
}
