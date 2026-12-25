package com.gresk.modules.rider.infrastructure.web.dto;

import java.time.Instant;
import java.util.UUID;

public record RiderAlertResponse(UUID id, UUID promoterId, UUID eventId, UUID riderId, String message, boolean read, Instant createdAt) {}
