package com.gresk.modules.ticket.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.ticket.application.dto.EventAccessStats;
import com.gresk.modules.ticket.application.port.in.GetEventAccessStatsUseCase;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import com.gresk.shared.domain.id.EventId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetEventAccessStatsService implements GetEventAccessStatsUseCase {

    static final int SLOT_MINUTES = 15;
    static final int SLOT_COUNT = 12;   // 3 h de flujo de acceso
    static final int RECENT_LIMIT = 8;

    private final TicketRepository ticketRepository;
    private final EventApi events;

    @Override
    @Transactional(readOnly = true)
    public EventAccessStats execute(UUID eventId, UUID promoterId) {
        EventView event = events.getOwned(eventId, promoterId);

        List<Ticket> tickets = ticketRepository.findSold(new EventId(eventId));
        List<Ticket> used = tickets.stream().filter(t -> t.getStatus() == TicketStatus.USED).toList();

        Instant now = Instant.now();
        Duration slot = Duration.ofMinutes(SLOT_MINUTES);
        // La última franja es la que contiene "ahora"; las anteriores van hacia atrás.
        Instant lastStart = now.truncatedTo(ChronoUnit.MINUTES)
                .minus(Duration.ofMinutes(now.atZone(ZoneOffset.UTC).getMinute() % SLOT_MINUTES));
        Instant firstStart = lastStart.minus(slot.multipliedBy(SLOT_COUNT - 1));

        int[] counts = new int[SLOT_COUNT];
        for (Ticket t : used) {
            if (t.getUsedAt() == null) continue;   // usada antes de registrar la hora
            Instant at = t.getUsedAt();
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
                .map(t -> new EventAccessStats.Scan(t.getId().value(), t.getUsedAt()))
                .toList();

        return new EventAccessStats(eventId, event.totalCapacity(), tickets.size(), used.size(),
                now, slots, recent);
    }
}
