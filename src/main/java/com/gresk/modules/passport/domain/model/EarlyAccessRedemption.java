package com.gresk.modules.passport.domain.model;

import java.time.Instant;
import java.util.UUID;

public final class EarlyAccessRedemption {

    private final UUID id;
    private final UUID userId;
    private final UUID eventId;
    private final Instant redeemedAt;

    private EarlyAccessRedemption(UUID id, UUID userId, UUID eventId, Instant redeemedAt) {
        this.id = id;
        this.userId = userId;
        this.eventId = eventId;
        this.redeemedAt = redeemedAt;
    }

    public static EarlyAccessRedemption create(UUID userId, UUID eventId) {
        return new EarlyAccessRedemption(UUID.randomUUID(), userId, eventId, Instant.now());
    }

    public static EarlyAccessRedemption reconstitute(UUID id, UUID userId, UUID eventId, Instant redeemedAt) {
        return new EarlyAccessRedemption(id, userId, eventId, redeemedAt);
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public UUID getEventId() { return eventId; }
    public Instant getRedeemedAt() { return redeemedAt; }
}
