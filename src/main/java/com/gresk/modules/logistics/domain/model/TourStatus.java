package com.gresk.modules.logistics.domain.model;

/** Por dónde va una gira. Terminada o cancelada, ya no cambia. */
public enum TourStatus {
    PLANNED,
    ACTIVE,
    COMPLETED,
    CANCELLED;

    public boolean canBecome(TourStatus target) {
        return switch (this) {
            case PLANNED -> target == ACTIVE || target == CANCELLED;
            case ACTIVE -> target == COMPLETED || target == CANCELLED;
            case COMPLETED, CANCELLED -> false;
        };
    }

    public boolean isClosed() {
        return this == COMPLETED || this == CANCELLED;
    }
}
