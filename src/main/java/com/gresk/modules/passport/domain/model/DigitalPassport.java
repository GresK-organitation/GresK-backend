package com.gresk.modules.passport.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** El pasaporte de un fan. Todo el mundo tiene uno; se guarda con el primer sello. */
public final class DigitalPassport {

    private final UUID userId;
    private final Instant createdAt;
    private LoyaltyLevel currentLevel;

    private DigitalPassport(UUID userId, LoyaltyLevel currentLevel, Instant createdAt) {
        this.userId = Objects.requireNonNull(userId);
        this.currentLevel = Objects.requireNonNull(currentLevel);
        this.createdAt = Objects.requireNonNull(createdAt);
    }

    public static DigitalPassport createFor(UUID userId) {
        return new DigitalPassport(userId, LoyaltyLevel.BRONZE, Instant.now());
    }

    public static DigitalPassport reconstitute(UUID userId, LoyaltyLevel currentLevel, Instant createdAt) {
        return new DigitalPassport(userId, currentLevel, createdAt);
    }

    /** El nivel sube o baja hasta el que corresponde a esos sellos. */
    public void applyStamps(long activeStamps) {
        currentLevel = LoyaltyLevel.forStamps(activeStamps);
    }

    public UUID getUserId() { return userId; }
    public LoyaltyLevel getCurrentLevel() { return currentLevel; }
    public Instant getCreatedAt() { return createdAt; }
}
