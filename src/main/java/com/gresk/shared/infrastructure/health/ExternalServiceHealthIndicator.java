package com.gresk.shared.infrastructure.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.actuate.health.Status;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

/**
 * Salud de un servicio de terceros. Si no responde, el estado es {@code DEGRADED} y no {@code DOWN}: la aplicación sigue en marcha con una función
 * menos, y reiniciarla no lo arregla. No entra en {@code liveness} ni en {@code readiness}.
 *
 * <p>El resultado se guarda un minuto, para que consultar la salud a menudo no se convierta en tráfico hacia el proveedor.
 */
public final class ExternalServiceHealthIndicator implements HealthIndicator {

    public static final Status DEGRADED = new Status("DEGRADED");

    private static final Duration CACHE = Duration.ofMinutes(1);

    /** Llama al servicio y lanza una excepción si no responde bien. */
    @FunctionalInterface
    public interface Check {
        void run() throws Exception;
    }

    private final Check check;
    private final Clock clock;

    private Health last;
    private Instant checkedAt = Instant.MIN;

    public ExternalServiceHealthIndicator(Check check) {
        this(check, Clock.systemUTC());
    }

    ExternalServiceHealthIndicator(Check check, Clock clock) {
        this.check = check;
        this.clock = clock;
    }

    @Override
    public synchronized Health health() {
        Instant now = clock.instant();
        if (last == null || !now.isBefore(checkedAt.plus(CACHE))) {
            last = ask();
            checkedAt = now;
        }
        return last;
    }

    /** Solo el tipo del error: el mensaje puede llevar direcciones o credenciales. */
    private Health ask() {
        try {
            check.run();
            return Health.up().build();
        } catch (Exception e) {
            return Health.status(DEGRADED).withDetail("error", e.getClass().getSimpleName()).build();
        }
    }
}
