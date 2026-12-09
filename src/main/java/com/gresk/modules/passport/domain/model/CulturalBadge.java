package com.gresk.modules.passport.domain.model;

import com.gresk.modules.passport.domain.model.valueobject.BadgeType;

import java.time.Instant;
import java.util.UUID;

public final class CulturalBadge {

    private final UUID id;
    private final UUID userId;
    private final BadgeType type;
    private final Instant earnedAt;
    private final String criteriaSnapshot;

    private CulturalBadge(UUID id, UUID userId, BadgeType type, Instant earnedAt, String criteriaSnapshot) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.earnedAt = earnedAt;
        this.criteriaSnapshot = criteriaSnapshot;
    }

    /** criteriaSnapshot documenta el motivo exacto del logro para transparencia frente al usuario. */
    public static CulturalBadge award(UUID userId, BadgeType type, String criteriaSnapshot) {
        return new CulturalBadge(UUID.randomUUID(), userId, type, Instant.now(), criteriaSnapshot);
    }

    public static CulturalBadge reconstitute(UUID id, UUID userId, BadgeType type, Instant earnedAt, String criteriaSnapshot) {
        return new CulturalBadge(id, userId, type, earnedAt, criteriaSnapshot);
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public BadgeType getType() { return type; }
    public Instant getEarnedAt() { return earnedAt; }
    public String getCriteriaSnapshot() { return criteriaSnapshot; }
}
