package com.gresk.modules.passport.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Alguien ha canjeado el acceso anticipado de un evento. Se escribe una vez y no cambia. */
public record EarlyAccessRedemption(UUID id, UUID userId, UUID eventId, Instant redeemedAt) {

    public EarlyAccessRedemption {
        Objects.requireNonNull(id);
        Objects.requireNonNull(userId);
        Objects.requireNonNull(eventId);
        Objects.requireNonNull(redeemedAt);
    }

    public static EarlyAccessRedemption of(UUID userId, UUID eventId) {
        return new EarlyAccessRedemption(UUID.randomUUID(), userId, eventId, Instant.now());
    }
}
