package com.gresk.modules.ticket.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketRevenue;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import com.gresk.shared.domain.id.EventId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeMap;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetEventSalesTimelineUseCase {

    private static final ZoneId ZONE = ZoneId.of("Europe/Madrid");

    private final TicketRepository ticketRepository;
    private final EventApi events;

    @Transactional(readOnly = true)
    public EventSalesTimeline execute(String eventId, String promoterId) {
        EventId id = EventId.of(eventId);
        EventView event = events.getOwned(id.value(), UUID.fromString(promoterId));

        List<Ticket> tickets = ticketRepository.findByEventId(id);
        TreeMap<LocalDate, Integer> perDay = new TreeMap<>();
        for (Ticket t : tickets) {
            if (!t.getStatus().isSold()) continue;
            perDay.merge(t.getPurchasedAt().withZoneSameInstant(ZONE).toLocalDate(), 1, Integer::sum);
        }

        List<EventSalesTimeline.Day> days = new ArrayList<>();
        int cumulative = 0;
        if (!perDay.isEmpty()) {
            LocalDate last = LocalDate.now(ZONE);
            if (perDay.lastKey().isAfter(last)) last = perDay.lastKey();
            for (LocalDate d = perDay.firstKey(); !d.isAfter(last); d = d.plusDays(1)) {
                int sold = perDay.getOrDefault(d, 0);
                cumulative += sold;
                days.add(new EventSalesTimeline.Day(d, sold, cumulative));
            }
        }

        return new EventSalesTimeline(
                eventId,
                event.totalCapacity(),
                cumulative,
                event.price(),
                event.currency(),
                event.date(),
                days,
                TicketRevenue.gross(tickets, event.price()),
                priceTiers(tickets, event.price()));
    }

    private static List<EventSalesTimeline.PriceTier> priceTiers(List<Ticket> tickets, BigDecimal basePrice) {
        // TreeMap compara con compareTo: 15 y 15.00 son el mismo precio
        TreeMap<BigDecimal, List<Ticket>> byPrice = new TreeMap<>();
        for (Ticket t : tickets) {
            if (!t.getStatus().isSold()) continue;
            byPrice.computeIfAbsent(TicketRevenue.paid(t, basePrice), p -> new ArrayList<>()).add(t);
        }
        return byPrice.entrySet().stream()
                .map(e -> new EventSalesTimeline.PriceTier(
                        e.getKey(),
                        e.getValue().stream()
                                .map(t -> t.getPurchasedAt().withZoneSameInstant(ZONE).toLocalDate())
                                .min(Comparator.naturalOrder()).orElseThrow(),
                        e.getValue().size(),
                        e.getKey().multiply(BigDecimal.valueOf(e.getValue().size()))))
                .sorted(Comparator.comparing(EventSalesTimeline.PriceTier::firstSoldOn))
                .toList();
    }
}
