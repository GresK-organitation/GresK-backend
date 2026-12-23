package com.gresk.modules.passport.infrastructure.persistence.entity;

import com.gresk.modules.passport.domain.model.BadgeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/** Se escribe una vez y no cambia: por eso no lleva versión. */
@Entity
@Table(name = "cultural_badges")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CulturalBadgeEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "badge_type", nullable = false, length = 30, updatable = false)
    private BadgeType badgeType;

    @Column(name = "earned_at", nullable = false, updatable = false)
    private Instant earnedAt;

    @Column(name = "criteria_snapshot", length = 500, updatable = false)
    private String criteria;
}
