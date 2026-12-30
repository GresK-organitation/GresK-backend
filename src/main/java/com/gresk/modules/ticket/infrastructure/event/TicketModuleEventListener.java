package com.gresk.modules.ticket.infrastructure.event;

import com.gresk.modules.event.api.event.EventCancelledEvent;
import com.gresk.modules.ticket.application.port.in.CancelEventTicketsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Escucha los conciertos cancelados para cancelar sus entradas. */
@Component
@RequiredArgsConstructor
public class TicketModuleEventListener {

    private final CancelEventTicketsUseCase cancelEventTickets;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(EventCancelledEvent event) {
        cancelEventTickets.execute(event.eventId());
    }
}
