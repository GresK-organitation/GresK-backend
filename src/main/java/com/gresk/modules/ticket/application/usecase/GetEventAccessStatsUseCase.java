package com.gresk.modules.ticket.application.usecase;

import com.gresk.modules.event.domain.exception.EventNotFoundException;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.modules.ticket.domain.exception.UnauthorizedTicketAccessException;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GetEventAccessStatsUseCase {

    static final int SLOT_MINUTES = 15;
    static final int SLOT_COUNT = 12;   // 3 h de flujo de acceso
    static final int RECENT_LIMIT = 8;

    private final TicketRepository ticketRepository;
    private final EventRepository eventRepository;

    @Transactional(readOnly = true)
    public EventAccessStats execute(String eventId, String promoterId) {
        EventId id = EventId.of(eventId);
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new EventNotFoundException("Event not found: " + eventId));

        if (!event.getPromoterId().equals(PromoterId.of(promoterId))) {
            throw new UnauthorizedTicketAccessException(
                    "Promoter " + promoterId + " cannot view access stats of this event");
        }

        List<Ticket> tickets = ticketRepository.findByEventId(id).stream()
                .filter(t -> t.getStatus() != TicketStatus.CANCELLED)
                .toList();
        List<Ticket> used = tickets.stream().filter(t -> t.getStatus() == TicketStatus.USED).toList();

        Instant now = Instant.now();
        Duration slot = Duration.ofMinutes(SLOT_MINUTES);
        // La última franja es la que contiene "ahora"; las anteriores van hacia atrás.
        Instant lastStart = now.truncatedTo(ChronoUnit.MINUTES)
                .minus(Duration.ofMinutes(now.atZone(java.time.ZoneOffset.UTC).getMinute() % SLOT_MINUTES));
        Instant firstStart = lastStart.minus(slot.multipliedBy(SLOT_COUNT - 1));

        int[] counts = new int[SLOT_COUNT];
        for (Ticket t : used) {
            if (t.getUsedAt() == null) continue;   // usada antes de registrar la hora
            Instant at = t.getUsedAt().toInstant();
            if (at.isBefore(firstStart) || !at.isBefore(lastStart.plus(slot))) continue;
            counts[(int) (Duration.between(firstStart, at).toMinutes() / SLOT_MINUTES)]++;
        }
        List<EventAccessStats.Slot> slots = new ArrayList<>();
        for (int i = 0; i < SLOT_COUNT; i++) {
            slots.add(new EventAccessStats.Slot(firstStart.plus(slot.multipliedBy(i)), counts[i]));
        }

        List<EventAccessStats.Scan> recent = used.stream()
                .filter(t -> t.getUsedAt() != null)
                .sorted(Comparator.comparing(Ticket::getUsedAt).reversed())
                .limit(RECENT_LIMIT)
                .map(t -> new EventAccessStats.Scan(t.getId().value().toString(), t.getUsedAt().toInstant()))
                .toList();

        return new EventAccessStats(eventId, event.getCapacity().total(), tickets.size(), used.size(),
                now, slots, recent);
    }
}
