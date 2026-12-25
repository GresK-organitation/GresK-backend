package com.gresk.modules.rider.application.dto;

import java.time.Instant;
import java.util.UUID;

/** Un concierto próximo con cosas obligatorias del rider sin confirmar. */
public record PendingRider(UUID eventId, String eventTitle, Instant eventDate, UUID riderId, String riderName, int unconfirmedRequiredCount,
                           int totalRequiredCount, int completionPercent) {}
