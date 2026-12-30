package com.gresk.modules.discovery.domain.model.nearby;

import java.time.Duration;
import java.time.Instant;

/** Hasta cuándo se buscan conciertos en el radar, contando desde ahora. */
public enum NearbyDateRange {

    TODAY(Duration.ofDays(1)),
    THIS_WEEKEND(Duration.ofDays(4)),
    THIS_WEEK(Duration.ofDays(7));

    private final Duration duration;

    NearbyDateRange(Duration duration) {
        this.duration = duration;
    }

    public Instant until(Instant now) {
        return now.plus(duration);
    }
}
