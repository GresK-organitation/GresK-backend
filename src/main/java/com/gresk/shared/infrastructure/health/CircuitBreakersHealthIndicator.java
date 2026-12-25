package com.gresk.shared.infrastructure.health;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreaker.State;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;

import java.util.Map;
import java.util.TreeMap;

/**
 * Claude, Gmail, Spotify y las demás API con circuit breaker. No las llama: mira si su circuito está abierto, es decir, si las últimas llamadas de
 * verdad han fallado.
 */
public final class CircuitBreakersHealthIndicator implements HealthIndicator {

    private final CircuitBreakerRegistry registry;

    public CircuitBreakersHealthIndicator(CircuitBreakerRegistry registry) {
        this.registry = registry;
    }

    @Override
    public Health health() {
        Map<String, State> states = new TreeMap<>();
        for (CircuitBreaker breaker : registry.getAllCircuitBreakers()) {
            states.put(breaker.getName(), breaker.getState());
        }
        Health.Builder health = states.containsValue(State.OPEN) ? Health.status(ExternalServiceHealthIndicator.DEGRADED) : Health.up();
        return health.withDetails(states).build();
    }
}
