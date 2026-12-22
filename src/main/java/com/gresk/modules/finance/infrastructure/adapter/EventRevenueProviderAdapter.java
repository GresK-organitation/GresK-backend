package com.gresk.modules.finance.infrastructure.adapter;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.finance.domain.model.valueobject.EventRevenueSnapshot;
import com.gresk.modules.finance.domain.port.out.EventRevenueProviderPort;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketRevenue;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Lookup de solo lectura hacia event/ticket, sin persistencia propia — mismo patrón que
 * ArtistTourHistoryAdapter (artist.infrastructure.adapters.tourhistory): calcula la
 * taquilla bruta en caliente (suma de lo pagado por cada ticket no cancelado).
 */
@Component
@RequiredArgsConstructor
public class EventRevenueProviderAdapter implements EventRevenueProviderPort {

    private final EventApi events;
    private final TicketRepository ticketRepository;

    @Override
    public EventRevenueSnapshot getRevenueSnapshot(UUID eventId) {
        EventView event = events.get(eventId);
        List<Ticket> tickets = ticketRepository.findByEventId(new EventId(eventId));
        long ticketsSold = tickets.stream().filter(t -> t.getStatus() != TicketStatus.CANCELLED).count();

        Money grossBoxOffice;
        if (event.price() != null) {
            grossBoxOffice = new Money(TicketRevenue.gross(tickets, event.price()), event.currency());
        } else {
            grossBoxOffice = Money.zero("EUR");
        }

        return new EventRevenueSnapshot(grossBoxOffice, (int) ticketsSold, Instant.now());
    }

    @Override
    public PromoterId getPromoterIdForEvent(UUID eventId) {
        return PromoterId.of(events.get(eventId).promoterId());
    }
}
