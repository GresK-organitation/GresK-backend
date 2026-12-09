package com.gresk.modules.venue.infrastructure.web.dto;

import java.time.Instant;
import java.util.List;

public record PromoterVenueProfileResponse(
        String id,
        String venueId,
        String contactName,
        String contactPhone,
        String contactEmail,
        String internalNotes,
        List<String> tags,
        Instant createdAt,
        Instant updatedAt
) {}
