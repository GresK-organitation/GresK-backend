package com.gresk.modules.passport.domain.model;

import com.gresk.shared.domain.exception.ValidationException;

import java.util.Objects;
import java.util.UUID;

/**
 * El acceso anticipado de un evento.
 *
 * @param minLevel nivel desde el que se puede canjear
 * @param quota    cuántas personas lo pueden canjear
 */
public record EarlyAccessConfig(UUID eventId, boolean enabled, LoyaltyLevel minLevel, int quota) {

    public EarlyAccessConfig {
        Objects.requireNonNull(eventId);
        Objects.requireNonNull(minLevel);
        if (quota < 0) throw new ValidationException("INVALID_EARLY_ACCESS", "El cupo de acceso anticipado no puede ser negativo");
    }

    public boolean admits(LoyaltyLevel level) {
        return enabled && level.isAtLeast(minLevel);
    }
}
