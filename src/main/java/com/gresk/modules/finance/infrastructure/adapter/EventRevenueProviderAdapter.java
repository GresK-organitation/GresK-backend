package com.gresk.modules.finance.infrastructure.adapter;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.finance.domain.model.valueobject.EventRevenueSnapshot;
import com.gresk.modules.finance.domain.port.out.EventRevenueProviderPort;
import com.gresk.modules.ticket.api.TicketApi;
import com.gresk.modules.ticket.api.TicketSalesView;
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
 * taquilla bruta en caliente (suma de lo pagado por cada entrada vendida).
 */
@Component
@RequiredArgsConstructor
public class EventRevenueProviderAdapter implements EventRevenueProviderPort {

    private final EventApi events;
    private final TicketApi tickets;

    @Override
    public EventRevenueSnapshot getRevenueSnapshot(UUID eventId) {
        EventView event = events.get(eventId);
        TicketSalesView sales = tickets.getSales(List.of(eventId)).get(eventId);
        Money grossBoxOffice = event.price() != null ? new Money(sales.gross(event.price()), event.currency()) : Money.zero("EUR");
        return new EventRevenueSnapshot(grossBoxOffice, sales.sold(), Instant.now());
    }

    @Override
    public PromoterId getPromoterIdForEvent(UUID eventId) {
        return PromoterId.of(events.get(eventId).promoterId());
    }
}
