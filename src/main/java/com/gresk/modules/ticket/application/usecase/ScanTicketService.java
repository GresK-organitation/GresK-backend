package com.gresk.modules.ticket.application.usecase;

import com.gresk.modules.event.api.EventTicketingApi;
import com.gresk.modules.ticket.api.event.TicketUsedEvent;
import com.gresk.modules.ticket.application.command.ScanTicketCommand;
import com.gresk.modules.ticket.application.port.in.ScanTicketUseCase;
import com.gresk.modules.ticket.domain.exception.TicketNotFoundException;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import com.gresk.shared.domain.id.TicketId;
import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** Valida una entrada en la puerta. La fila va bloqueada: dos lectores a la vez no la dan por buena dos veces. */
@Service
@RequiredArgsConstructor
public class ScanTicketService implements ScanTicketUseCase {

    private final TicketRepository ticketRepository;
    private final EventTicketingApi eventTicketing;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    @Timed("gresk.usecase")
    public Ticket execute(ScanTicketCommand command) {
        Ticket ticket = ticketRepository.findByIdForUpdate(new TicketId(command.ticketId()))
                .orElseThrow(TicketNotFoundException::new);
        UUID eventId = ticket.getEventId().value();
        // Con el mismo error que si no existiera: no se revela que la entrada es de otra promotora.
        if (!eventTicketing.isOwnedBy(eventId, command.promoterId())) {
            throw new TicketNotFoundException();
        }

        ticket.markAsUsed();
        // Después de mirar la entrada: si está usada o cancelada, ese es el motivo que interesa en la puerta.
        eventTicketing.requireDoorsOpen(eventId);
        ticketRepository.save(ticket);
        eventPublisher.publishEvent(new TicketUsedEvent(
                ticket.getId().value(), ticket.getUserId().value(), eventId));
        return ticket;
    }
}
