package com.gresk.modules.tastemaker.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * El hecho de que una compra de ticket se originó en una recomendación
 * publicada. Es un registro inmutable (nunca se edita ni transiciona de
 * estado) escrito por {@code TastemakerModuleEventListener} al reaccionar
 * a {@code TicketPurchasedEvent} del módulo ticket — alimenta las métricas
 * de "influencia orgánica" del CRM B2B, sin que ticket conozca tastemaker.
 */
public record RecommendationAttribution(
        UUID id,
        RecommendationId recommendationId,
        TastemakerId tastemakerId,
        UUID ticketId,
        UUID userId,
        UUID eventId,
        Instant attributedAt) {

    public RecommendationAttribution {
        Objects.requireNonNull(id, "id is required");
        Objects.requireNonNull(recommendationId, "recommendationId is required");
        Objects.requireNonNull(tastemakerId, "tastemakerId is required");
        Objects.requireNonNull(ticketId, "ticketId is required");
        Objects.requireNonNull(userId, "userId is required");
        Objects.requireNonNull(eventId, "eventId is required");
        Objects.requireNonNull(attributedAt, "attributedAt is required");
    }

    public static RecommendationAttribution attribute(RecommendationId recommendationId, TastemakerId tastemakerId,
                                                        UUID ticketId, UUID userId, UUID eventId) {
        return new RecommendationAttribution(
                UUID.randomUUID(), recommendationId, tastemakerId, ticketId, userId, eventId, Instant.now());
    }
}
