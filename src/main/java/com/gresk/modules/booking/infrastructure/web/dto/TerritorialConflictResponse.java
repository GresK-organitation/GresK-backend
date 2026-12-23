package com.gresk.modules.booking.infrastructure.web.dto;

import java.time.Instant;
import java.util.UUID;

public record TerritorialConflictResponse(UUID conflictingBookingId, String venueName, Instant eventDate) {}
