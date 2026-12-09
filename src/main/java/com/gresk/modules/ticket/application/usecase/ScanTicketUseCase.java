package com.gresk.modules.ticket.application.usecase;

import com.gresk.modules.event.domain.exception.EventNotFoundException;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.modules.ticket.application.event.TicketUsedEvent;
import com.gresk.modules.ticket.application.port.in.ScanTicketPort;
import com.gresk.modules.ticket.domain.exception.TicketNotFoundException;
import com.gresk.modules.ticket.domain.exception.UnauthorizedTicketAccessException;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketId;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ScanTicketUseCase implements ScanTicketPort {

    private final TicketRepository ticketRepository;
    private final EventRepository eventRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Ticket execute(ScanTicketCommand command) {
        TicketId ticketId = TicketId.from(command.ticketId());
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException("Ticket not found: " + command.ticketId()));

        Event event = eventRepository.findById(ticket.getEventId())
                .orElseThrow(() -> new EventNotFoundException("Event not found: " + ticket.getEventId().value()));

        if (!event.getPromoterId().equals(PromoterId.of(command.scanningPromoterId()))) {
            throw new UnauthorizedTicketAccessException(
                    "Promoter " + command.scanningPromoterId() + " cannot scan tickets for this event");
        }

        ticket.markAsUsed();
        ticketRepository.save(ticket);

        eventPublisher.publishEvent(new TicketUsedEvent(this,
                ticket.getId().value(), ticket.getUserId().value(), ticket.getEventId().value()));

        return ticket;
    }
}
