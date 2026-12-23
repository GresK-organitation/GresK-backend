package com.gresk.modules.passport.infrastructure.web.dto;

import com.gresk.modules.passport.domain.model.BadgeType;
import com.gresk.modules.passport.domain.model.LoyaltyLevel;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record PassportResponse(UUID userId, LoyaltyLevel currentLevel, List<StampResponse> stamps,
                               @Schema(description = "Solo las que ya ha ganado") List<BadgeResponse> badges) {

    public record StampResponse(UUID id, UUID eventId, String eventTitle, String posterAssetId,
                                @Schema(description = "null si el concierto no tenía cartel") String posterUrl, String venueName, String venueCity,
                                Instant eventDate, Instant issuedAt) {}

    public record BadgeResponse(BadgeType type, Instant earnedAt, @Schema(description = "Por qué se la ha ganado") String criteria) {}
}
