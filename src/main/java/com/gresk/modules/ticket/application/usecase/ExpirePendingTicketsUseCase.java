package com.gresk.modules.ticket.application.usecase;

import com.gresk.modules.ticket.domain.model.TicketId;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/** Cancela las entradas que llevan demasiado tiempo pendientes de pago y libera su plaza. */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExpirePendingTicketsUseCase {

    static final Duration PAYMENT_TIMEOUT = Duration.ofMinutes(15);

    private final TicketRepository ticketRepository;
    private final TicketReservationService reservations;

    /**
     * Cada entrada va en su transacción: si una falla, las demás se cancelan igual.
     *
     * @return cuántas ha cancelado
     */
    public int execute(Instant now) {
        int expired = 0;
        for (TicketId id : ticketRepository.findPendingPaymentBefore(now.minus(PAYMENT_TIMEOUT))) {
            try {
                if (reservations.cancelPending(id)) expired++;
            } catch (RuntimeException e) {
                log.error("No se ha podido cancelar la entrada pendiente {}", id.value(), e);
            }
        }
        if (expired > 0) log.info("{} entradas sin pagar canceladas", expired);
        return expired;
    }
}
