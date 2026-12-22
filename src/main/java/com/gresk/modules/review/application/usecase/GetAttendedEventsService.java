package com.gresk.modules.review.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.review.application.dto.AttendedEvent;
import com.gresk.modules.review.application.port.in.GetAttendedEventsUseCase;
import com.gresk.modules.review.domain.model.Review;
import com.gresk.modules.review.domain.port.out.ReviewRepository;
import com.gresk.modules.ticket.api.TicketApi;
import com.gresk.modules.ticket.api.TicketView;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.TicketId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetAttendedEventsService implements GetAttendedEventsUseCase {

    private final TicketApi tickets;
    private final EventApi events;
    private final ReviewRepository reviews;

    /** Qué conciertos han empezado lo sabe otro módulo, así que la página se corta aquí y no en la base de datos. */
    @Override
    public PageResult<AttendedEvent> execute(UUID userId, PageQuery page) {
        Instant now = Instant.now();
        List<TicketView> mine = tickets.findSoldTo(userId);
        Map<UUID, EventView> byId = events.findAll(mine.stream().map(TicketView::eventId).toList());
        List<TicketView> attended = mine.stream()
                .filter(ticket -> byId.containsKey(ticket.eventId()) && byId.get(ticket.eventId()).hasStarted(now))
                .sorted(Comparator.comparing((TicketView ticket) -> byId.get(ticket.eventId()).date()).reversed())
                .toList();
        List<TicketView> content = attended.stream().skip(page.offset()).limit(page.size()).toList();
        Map<UUID, Review> reviewByTicket = content.isEmpty() ? Map.of()
                : reviews.findByTicketIds(content.stream().map(ticket -> new TicketId(ticket.id())).toList()).stream()
                        .collect(Collectors.toMap(review -> review.getTicketId().value(), Function.identity()));
        return new PageResult<>(content.stream()
                .map(ticket -> new AttendedEvent(ticket, byId.get(ticket.eventId()), reviewByTicket.get(ticket.id()))).toList(),
                page, attended.size());
    }
}
