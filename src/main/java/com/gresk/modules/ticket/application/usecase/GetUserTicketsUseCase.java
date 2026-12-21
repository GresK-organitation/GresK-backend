package com.gresk.modules.ticket.application.usecase;

import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;

import java.util.List;
import java.util.UUID;

public class GetUserTicketsUseCase {

    private final TicketRepository ticketRepository;

    public GetUserTicketsUseCase(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public List<Ticket> execute(GetUserTicketsQuery query) {
        return ticketRepository.findAllByUserId(UUID.fromString(query.userId()));
    }
}
