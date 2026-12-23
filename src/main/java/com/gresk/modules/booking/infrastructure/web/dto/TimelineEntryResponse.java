package com.gresk.modules.booking.infrastructure.web.dto;

import com.gresk.modules.booking.domain.model.BookingStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

public record TimelineEntryResponse(
        UUID bookingId, String venueName, Instant eventDate, BookingStatus status, int pendingMilestones,
        @Schema(description = "El hito pendiente más cercano; `null` si no queda ninguno") String nextMilestoneTitle) {}
