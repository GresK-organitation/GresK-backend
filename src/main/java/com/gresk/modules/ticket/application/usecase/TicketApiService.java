package com.gresk.modules.ticket.application.usecase;

import com.gresk.modules.ticket.api.TicketApi;
import com.gresk.modules.ticket.api.TicketSalesView;
import com.gresk.modules.ticket.api.TicketView;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketSales;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.TicketId;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TicketApiService implements TicketApi {

    private final TicketRepository tickets;

    @Override
    public Optional<TicketView> findSold(UUID ticketId) {
        return tickets.findById(new TicketId(ticketId)).filter(ticket -> ticket.getStatus().isSold()).map(TicketApiService::toView);
    }

    @Override
    public List<TicketView> findSoldTo(UUID userId) {
        return tickets.findSoldTo(UserId.of(userId)).stream().map(TicketApiService::toView).toList();
    }

    @Override
    public List<UUID> findAttendees(UUID eventId) {
        return tickets.findAttendees(new EventId(eventId)).stream().map(UserId::value).toList();
    }

    @Override
    public Map<UUID, TicketSalesView> getSales(Collection<UUID> eventIds) {
        Map<EventId, TicketSales> sales = eventIds.isEmpty() ? Map.of()
                : tickets.sumSales(eventIds.stream().map(EventId::new).collect(Collectors.toSet()));
        return eventIds.stream().distinct().collect(Collectors.toMap(Function.identity(), id -> toView(sales.get(new EventId(id)))));
    }

    private static TicketView toView(Ticket ticket) {
        return new TicketView(ticket.getId().value(), ticket.getUserId().value(), ticket.getEventId().value(),
                ticket.getStatus() == TicketStatus.USED);
    }

    private static TicketSalesView toView(TicketSales sales) {
        return sales == null ? TicketSalesView.NONE : new TicketSalesView(sales.sold(), sales.paid(), sales.unpriced(), sales.used());
    }
}
