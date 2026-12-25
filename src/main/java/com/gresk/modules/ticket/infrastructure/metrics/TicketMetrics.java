package com.gresk.modules.ticket.infrastructure.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Entradas vendidas y entradas validadas en la puerta. Ver {@code docs/observability.md}.
 *
 * <p>Va por fuera de la transacción ({@code @Order}): cuenta lo que ha quedado guardado.
 */
@Aspect
@Component
@Order(0)
@RequiredArgsConstructor
class TicketMetrics {

    private final MeterRegistry metrics;

    @AfterReturning("execution(* com.gresk.modules.ticket.application.port.in.PurchaseTicketUseCase.execute(..))")
    void sold() {
        metrics.counter("gresk.tickets.sold").increment();
    }

    @AfterReturning("execution(* com.gresk.modules.ticket.application.port.in.ScanTicketUseCase.execute(..))")
    void scanned() {
        metrics.counter("gresk.tickets.scanned").increment();
    }
}
