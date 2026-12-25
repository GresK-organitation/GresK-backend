package com.gresk.modules.account.infrastructure.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Cuentas nuevas, de fans y de promotoras. Ver {@code docs/observability.md}.
 *
 * <p>Va por fuera de la transacción ({@code @Order}): cuenta lo que ha quedado guardado.
 */
@Aspect
@Component
@Order(0)
@RequiredArgsConstructor
class AccountMetrics {

    private final MeterRegistry metrics;

    @AfterReturning("execution(* com.gresk.modules.account.application.port.in.RegisterUserAccountUseCase.execute(..))")
    void fan() {
        registered("fan");
    }

    @AfterReturning("execution(* com.gresk.modules.account.application.port.in.RegisterPromoterAccountUseCase.execute(..))")
    void promoter() {
        registered("promotora");
    }

    private void registered(String type) {
        metrics.counter("gresk.accounts.registered", "tipo", type).increment();
    }
}
