package com.gresk.shared.infrastructure.ratelimit;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.internal.AtomicRateLimiter;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/**
 * Límites de las peticiones que llegan, por IP o por email. Usa los {@code RateLimiter} de Resilience4j, igual que
 * los clientes externos; la diferencia es que aquí hay uno por clave y nunca se espera turno.
 *
 * <p>El recuento vive en la memoria de cada instancia: con varias, el límite real se multiplica por su número.
 */
@Component
public class RateLimits {

    private static final int MAX_KEYS = 50_000;

    private final Map<RateLimit, Buckets> buckets = new EnumMap<>(RateLimit.class);

    public RateLimits(RateLimitProperties properties) {
        properties.rules().forEach((limit, rule) -> buckets.put(limit, new Buckets(rule)));
    }

    /**
     * Cuenta una petición.
     *
     * @throws RateLimitExceededException si {@code key} ya ha gastado las de este periodo
     */
    public void check(RateLimit limit, String key) {
        AtomicRateLimiter limiter = buckets.get(limit).of(key.strip().toLowerCase(Locale.ROOT));
        if (!limiter.acquirePermission()) {
            throw new RateLimitExceededException(Duration.ofNanos(limiter.getDetailedMetrics().getNanosToWait()));
        }
    }

    private static final class Buckets {

        private final RateLimiterConfig config;
        private final Cache<String, AtomicRateLimiter> byKey;

        Buckets(RateLimitProperties.Rule rule) {
            this.config = RateLimiterConfig.custom()
                    .limitForPeriod(rule.limit())
                    .limitRefreshPeriod(rule.period())
                    .timeoutDuration(Duration.ZERO)
                    .build();
            // Pasado un periodo sin usarse, el contador estaría lleno: da igual olvidarlo
            this.byKey = Caffeine.newBuilder().maximumSize(MAX_KEYS).expireAfterAccess(rule.period().multipliedBy(2)).build();
        }

        AtomicRateLimiter of(String key) {
            return byKey.get(key, k -> new AtomicRateLimiter("incoming", config));
        }
    }
}
