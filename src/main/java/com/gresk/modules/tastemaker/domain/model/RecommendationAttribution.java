package com.gresk.modules.tastemaker.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Una compra que llegó desde una recomendación. Se escribe una vez y no cambia. */
public record RecommendationAttribution(UUID id, RecommendationId recommendationId, TastemakerId tastemakerId, UUID ticketId, UUID userId,
                                        UUID eventId, Instant attributedAt) {

    public RecommendationAttribution {
        Objects.requireNonNull(id);
        Objects.requireNonNull(recommendationId);
        Objects.requireNonNull(tastemakerId);
        Objects.requireNonNull(ticketId);
        Objects.requireNonNull(userId);
        Objects.requireNonNull(eventId);
        Objects.requireNonNull(attributedAt);
    }

    public static RecommendationAttribution of(Recommendation recommendation, UUID ticketId, UUID userId, UUID eventId) {
        return new RecommendationAttribution(UUID.randomUUID(), recommendation.getId(), recommendation.getTastemakerId(), ticketId, userId,
                eventId, Instant.now());
    }
}
