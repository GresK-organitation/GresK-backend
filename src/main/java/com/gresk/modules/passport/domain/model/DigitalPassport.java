package com.gresk.modules.passport.domain.model;

import com.gresk.modules.passport.domain.model.valueobject.LoyaltyLevel;

import java.time.Instant;
import java.util.UUID;

public final class DigitalPassport {

    private final UUID userId;
    private final Instant createdAt;
    private LoyaltyLevel currentLevel;

    private DigitalPassport(UUID userId, LoyaltyLevel currentLevel, Instant createdAt) {
        this.userId = userId;
        this.currentLevel = currentLevel;
        this.createdAt = createdAt;
    }

    public static DigitalPassport createFor(UUID userId) {
        return new DigitalPassport(userId, LoyaltyLevel.BRONZE, Instant.now());
    }

    public static DigitalPassport reconstitute(UUID userId, LoyaltyLevel currentLevel, Instant createdAt) {
        return new DigitalPassport(userId, currentLevel, createdAt);
    }

    /** @return true si el nivel resultante es superior al actual (subida de nivel) */
    public boolean applyLevel(LoyaltyLevel resolvedLevel) {
        boolean leveledUp = resolvedLevel.isHigherThan(currentLevel);
        this.currentLevel = resolvedLevel;
        return leveledUp;
    }

    public UUID getUserId() { return userId; }
    public LoyaltyLevel getCurrentLevel() { return currentLevel; }
    public Instant getCreatedAt() { return createdAt; }
}
