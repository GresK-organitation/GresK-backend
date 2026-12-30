package com.gresk.modules.passport.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Una insignia ganada. Se escribe una vez y no cambia.
 *
 * @param criteria por qué se la ha ganado, para enseñárselo
 */
public record CulturalBadge(UUID id, UUID userId, BadgeType type, Instant earnedAt, String criteria) {

    public CulturalBadge {
        Objects.requireNonNull(id);
        Objects.requireNonNull(userId);
        Objects.requireNonNull(type);
        Objects.requireNonNull(earnedAt);
    }

    public static CulturalBadge award(UUID userId, BadgeType type, String criteria) {
        return new CulturalBadge(UUID.randomUUID(), userId, type, Instant.now(), criteria);
    }
}
