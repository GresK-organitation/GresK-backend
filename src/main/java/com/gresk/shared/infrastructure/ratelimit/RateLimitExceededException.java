package com.gresk.shared.infrastructure.ratelimit;

import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;

import java.time.Duration;

/** Demasiadas peticiones (429). La respuesta dice en {@code Retry-After} cuánto esperar. */
public class RateLimitExceededException extends DomainException {

    private final Duration retryAfter;

    public RateLimitExceededException(Duration retryAfter) {
        super(ErrorCategory.RATE_LIMITED, "TOO_MANY_REQUESTS", "Too many requests");
        this.retryAfter = retryAfter;
    }

    /** Segundos enteros, hacia arriba y al menos uno. */
    public long retryAfterSeconds() {
        return Math.max(1, (retryAfter.toMillis() + 999) / 1000);
    }
}
