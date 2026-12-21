package com.gresk.modules.ticket.application.usecase;

import com.gresk.modules.event.domain.exception.EventNotFoundException;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.event.domain.model.Price;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.modules.ticket.domain.exception.UnauthorizedTicketAccessException;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketRevenue;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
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

@Service
@RequiredArgsConstructor
public class GetEventSalesTimelineUseCase {

    private static final ZoneId ZONE = ZoneId.of("Europe/Madrid");

    private final TicketRepository ticketRepository;
    private final EventRepository eventRepository;

    @Transactional(readOnly = true)
    public EventSalesTimeline execute(String eventId, String promoterId) {
        EventId id = EventId.of(eventId);
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new EventNotFoundException("Event not found: " + eventId));

        if (!event.getPromoterId().equals(PromoterId.of(promoterId))) {
            throw new UnauthorizedTicketAccessException(
                    "Promoter " + promoterId + " cannot view sales of this event");
        }

        List<Ticket> tickets = ticketRepository.findByEventId(id);
        TreeMap<LocalDate, Integer> perDay = new TreeMap<>();
        for (Ticket t : tickets) {
            if (t.getStatus() == TicketStatus.CANCELLED) continue;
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
                event.getCapacity().total(),
                cumulative,
                event.getPrice().amount(),
                event.getPrice().currency(),
                event.getEventDate(),
                days,
                TicketRevenue.gross(tickets, event.getPrice()),
                priceTiers(tickets, event.getPrice()));
    }

    private static List<EventSalesTimeline.PriceTier> priceTiers(List<Ticket> tickets, Price basePrice) {
        // TreeMap compara con compareTo: 15 y 15.00 son el mismo precio
        TreeMap<BigDecimal, List<Ticket>> byPrice = new TreeMap<>();
        for (Ticket t : tickets) {
            if (t.getStatus() == TicketStatus.CANCELLED) continue;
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
