package com.gresk.modules.rider.infrastructure.web.dto;

import java.time.Instant;
import java.util.UUID;

public record PendingRiderResponse(UUID eventId, String eventTitle, Instant eventDate, UUID riderId, String riderName, int unconfirmedRequiredCount,
                                   int totalRequiredCount, int completionPercent) {}
