package com.gresk.modules.ticket.application.usecase;

import com.gresk.modules.ticket.api.TicketApi;
import com.gresk.modules.ticket.api.TicketView;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketId;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TicketQueryService implements TicketApi {

    private final TicketRepository ticketRepository;

    @Override
    public Optional<TicketView> findSold(UUID ticketId) {
        return ticketRepository.findById(new TicketId(ticketId))
                .filter(ticket -> ticket.getStatus().isSold())
                .map(TicketQueryService::toView);
    }

    private static TicketView toView(Ticket ticket) {
        return new TicketView(ticket.getId().value(), ticket.getUserId().value(), ticket.getEventId().value(),
                ticket.getStatus() == TicketStatus.USED);
    }
}
