package com.gresk.modules.tastemaker.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/** Se escribe una vez y no cambia: por eso no lleva versión. */
@Entity
@Table(name = "recommendation_attributions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RecommendationAttributionEntity {

    @Id
    private UUID id;

    @Column(name = "recommendation_id", nullable = false, updatable = false)
    private UUID recommendationId;

    @Column(name = "tastemaker_id", nullable = false, updatable = false)
    private UUID tastemakerId;

    @Column(name = "ticket_id", nullable = false, updatable = false)
    private UUID ticketId;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "event_id", nullable = false, updatable = false)
    private UUID eventId;

    @Column(name = "attributed_at", nullable = false, updatable = false)
    private Instant attributedAt;
}
