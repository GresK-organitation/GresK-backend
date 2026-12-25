package com.gresk.shared.infrastructure.ratelimit;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/** Cada límite tiene que estar configurado: si falta uno, la aplicación no arranca. */
@ConfigurationProperties(prefix = "gresk.rate-limit")
public record RateLimitProperties(Map<RateLimit, Rule> rules) {

    /** Hasta {@code limit} peticiones cada {@code period}. */
    public record Rule(int limit, Duration period) {}

    public RateLimitProperties {
        Set<RateLimit> missing = EnumSet.allOf(RateLimit.class);
        if (rules != null) missing.removeAll(rules.keySet());
        if (!missing.isEmpty()) {
            throw new IllegalArgumentException("Faltan límites en gresk.rate-limit.rules: " + missing);
        }
    }
}
