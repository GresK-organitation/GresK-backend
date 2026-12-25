package com.gresk.modules.ticket.application.usecase;

import com.gresk.modules.ticket.application.port.in.ExpirePendingTicketsUseCase;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import com.gresk.shared.domain.id.TicketId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExpirePendingTicketsService implements ExpirePendingTicketsUseCase {

    static final Duration PAYMENT_TIMEOUT = Duration.ofMinutes(15);

    private final TicketRepository ticketRepository;
    private final TicketReservationService reservations;

    /** Cada entrada va en su transacción: si una falla, las demás se cancelan igual. */
    @Override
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
