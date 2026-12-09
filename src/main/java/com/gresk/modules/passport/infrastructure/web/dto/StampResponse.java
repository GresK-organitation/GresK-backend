package com.gresk.modules.passport.infrastructure.web.dto;

import java.util.UUID;

public record StampResponse(UUID id, UUID eventId, String eventTitle, String posterAssetId,
                             String venueName, String venueCity, String eventDate, String issuedAt) {}
