package com.gresk.modules.ticket.application.usecase;

import com.gresk.modules.event.api.EventTicketingApi;
import com.gresk.modules.ticket.application.event.TicketUsedEvent;
import com.gresk.modules.ticket.application.port.in.ScanTicketPort;
import com.gresk.modules.ticket.domain.exception.TicketNotFoundException;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketId;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** Valida una entrada en la puerta. La fila va bloqueada: dos lectores a la vez no la dan por buena dos veces. */
@Service
@RequiredArgsConstructor
public class ScanTicketUseCase implements ScanTicketPort {

    private final TicketRepository ticketRepository;
    private final EventTicketingApi eventTicketing;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public Ticket execute(ScanTicketCommand command) {
        Ticket ticket = ticketRepository.findByIdForUpdate(TicketId.from(command.ticketId()))
                .orElseThrow(TicketNotFoundException::new);
        UUID eventId = ticket.getEventId().value();
        // Con el mismo error que si no existiera: no se revela que la entrada es de otra promotora.
        if (!eventTicketing.isOwnedBy(eventId, UUID.fromString(command.scanningPromoterId()))) {
            throw new TicketNotFoundException();
        }

        ticket.markAsUsed();
        ticketRepository.save(ticket);
        eventPublisher.publishEvent(new TicketUsedEvent(this,
                ticket.getId().value(), ticket.getUserId().value(), eventId));
        return ticket;
    }
}
