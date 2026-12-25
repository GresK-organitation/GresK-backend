package com.gresk.modules.show.domain.model.valueobject;

import com.gresk.modules.show.domain.exception.InvalidShowDataException;

import java.time.Duration;
import java.time.Instant;

/** Desde cuándo y hasta cuándo está reservado el recinto, en opción. */
public record HoldWindow(Instant placedAt, Instant expiresAt) {

    public HoldWindow {
        if (placedAt == null || expiresAt == null || !expiresAt.isAfter(placedAt)) {
            throw new InvalidShowDataException("La opción tiene que caducar después de empezar.");
        }
    }

    public static HoldWindow startingNow(Duration duration) {
        Instant now = Instant.now();
        return new HoldWindow(now, now.plus(duration));
    }

    public boolean isExpired(Instant now) {
        return now.isAfter(expiresAt);
    }
}
