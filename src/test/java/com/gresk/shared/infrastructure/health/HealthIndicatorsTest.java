package com.gresk.shared.infrastructure.health;

import com.gresk.shared.infrastructure.health.ExternalServiceHealthIndicator.Check;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.health.Status;

import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

class HealthIndicatorsTest {

    private static final Instant NOW = Instant.parse("2026-12-24T20:00:00Z");

    @Test
    void unTerceroCaidoDegradaPeroNoTumba() {
        var health = new ExternalServiceHealthIndicator(() -> {
            throw new IOException("clave s3cr3ta en https://proveedor");
        }).health();

        assertThat(health.getStatus()).isEqualTo(ExternalServiceHealthIndicator.DEGRADED);
        assertThat(health.getDetails()).containsExactly(java.util.Map.entry("error", "IOException"));
    }

    @Test
    void siRespondeEstaBien() {
        assertThat(new ExternalServiceHealthIndicator(() -> {}).health().getStatus()).isEqualTo(Status.UP);
    }

    @Test
    void noPreguntaMasDeUnaVezPorMinuto() {
        AtomicInteger calls = new AtomicInteger();
        AtomicInteger seconds = new AtomicInteger();
        Check check = calls::incrementAndGet;
        var indicator = new ExternalServiceHealthIndicator(check, new Clock() {
            @Override public ZoneOffset getZone() { return ZoneOffset.UTC; }
            @Override public Clock withZone(java.time.ZoneId zone) { return this; }
            @Override public Instant instant() { return NOW.plus(Duration.ofSeconds(seconds.get())); }
        });

        indicator.health();
        seconds.set(59);
        indicator.health();
        assertThat(calls).hasValue(1);

        seconds.set(60);
        indicator.health();
        assertThat(calls).hasValue(2);
    }

    @Test
    void unCircuitoAbiertoDegradaYSeVeCual() {
        var registry = CircuitBreakerRegistry.ofDefaults();
        registry.circuitBreaker("spotify");
        var claude = registry.circuitBreaker("claudeApi");
        var indicator = new CircuitBreakersHealthIndicator(registry);
        assertThat(indicator.health().getStatus()).isEqualTo(Status.UP);

        claude.transitionToOpenState();

        assertThat(indicator.health().getStatus()).isEqualTo(ExternalServiceHealthIndicator.DEGRADED);
        assertThat(indicator.health().getDetails()).hasToString("{claudeApi=OPEN, spotify=CLOSED}");
    }
}
