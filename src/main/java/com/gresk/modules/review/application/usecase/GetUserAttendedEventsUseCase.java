package com.gresk.modules.review.application.usecase;

import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventStatus;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.modules.review.domain.port.out.ReviewRepository;
import com.gresk.modules.review.infrastructure.web.AttendedEventResponse;
import com.gresk.modules.review.infrastructure.web.AttendedEventResponseMapper;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetUserAttendedEventsUseCase {

    private final TicketRepository             ticketRepository;
    private final EventRepository              eventRepository;
    private final ReviewRepository             reviewRepository;
    private final AttendedEventResponseMapper  mapper;

    @Transactional(readOnly = true)
    public List<AttendedEventResponse> execute(UUID userId) {
        UserId uid = UserId.of(userId);

        Instant now = Instant.now();

        // "Asistido" = la entrada sigue siendo válida y el concierto ya ha empezado.
        return ticketRepository.findByUserId(uid).stream()
                .filter(ticket -> ticket.getStatus() != TicketStatus.CANCELLED)
                .map(ticket -> {
                    Event event = eventRepository.findById(ticket.getEventId())
                            .orElseThrow(() -> new IllegalStateException(
                                    "Event not found for ticket: " + ticket.getId()));
                    if (!hasStarted(event, now)) return null;
                    return mapper.toResponse(ticket, event,
                            reviewRepository.findByTicketId(ticket.getId()).orElse(null));
                })
                .filter(Objects::nonNull)
                .toList();
    }

    private static boolean hasStarted(Event event, Instant now) {
        return event.getStatus() != EventStatus.CANCELLED
                && event.getEventDate() != null
                && !event.getEventDate().isAfter(now);
    }
}
