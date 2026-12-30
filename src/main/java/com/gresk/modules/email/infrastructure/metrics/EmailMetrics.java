package com.gresk.modules.email.infrastructure.metrics;

import com.gresk.modules.email.application.port.in.ProcessEmailUseCase.Outcome;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Correos que se han intentado clasificar, según cómo ha acabado. Ver {@code docs/observability.md}.
 *
 * <p>Va por fuera de la transacción ({@code @Order}): cuenta lo que ha quedado guardado.
 */
@Aspect
@Component
@Order(0)
@RequiredArgsConstructor
class EmailMetrics {

    private final MeterRegistry metrics;

    @AfterReturning(pointcut = "execution(* com.gresk.modules.email.application.port.in.ProcessEmailUseCase.execute(..))", returning = "outcome")
    void processed(Outcome outcome) {
        if (outcome == Outcome.SKIPPED) return;
        metrics.counter("gresk.emails.processed", "resultado", outcome == Outcome.CLASSIFIED ? "clasificado" : "fallido").increment();
    }
}
