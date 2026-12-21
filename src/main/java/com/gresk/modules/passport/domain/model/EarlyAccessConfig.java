package com.gresk.modules.passport.domain.model;

import com.gresk.shared.domain.exception.ValidationException;
import com.gresk.modules.passport.domain.model.valueobject.LoyaltyLevel;

import java.util.UUID;

/** Un evento = como mucho una configuración de early access, definida por su promotor. */
public final class EarlyAccessConfig {

    private final UUID eventId;
    private boolean enabled;
    private LoyaltyLevel minLevel;
    private int quota;

    private EarlyAccessConfig(UUID eventId, boolean enabled, LoyaltyLevel minLevel, int quota) {
        this.eventId = eventId;
        this.enabled = enabled;
        this.minLevel = minLevel;
        this.quota = quota;
    }

    public static EarlyAccessConfig configure(UUID eventId, boolean enabled, LoyaltyLevel minLevel, int quota) {
        if (quota < 0) {
            throw new ValidationException("INVALID_EARLY_ACCESS", "El cupo de early access no puede ser negativo");
        }
        return new EarlyAccessConfig(eventId, enabled, minLevel, quota);
    }

    public static EarlyAccessConfig reconstitute(UUID eventId, boolean enabled, LoyaltyLevel minLevel, int quota) {
        return new EarlyAccessConfig(eventId, enabled, minLevel, quota);
    }

    public boolean isEligible(LoyaltyLevel userLevel) {
        return enabled && userLevel.isAtLeast(minLevel);
    }

    public UUID getEventId() { return eventId; }
    public boolean isEnabled() { return enabled; }
    public LoyaltyLevel getMinLevel() { return minLevel; }
    public int getQuota() { return quota; }
}
