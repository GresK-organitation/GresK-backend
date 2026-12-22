package com.gresk.modules.review.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.review.domain.port.out.ReviewRepository;
import com.gresk.modules.review.infrastructure.web.AttendedEventResponse;
import com.gresk.modules.review.infrastructure.web.AttendedEventResponseMapper;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import com.gresk.shared.domain.id.UserId;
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
    private final EventApi events;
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
                    EventView event = events.find(ticket.getEventId().value())
                            .orElseThrow(() -> new IllegalStateException(
                                    "Event not found for ticket: " + ticket.getId()));
                    if (!event.hasStarted(now)) return null;
                    return mapper.toResponse(ticket, event,
                            reviewRepository.findByTicketId(ticket.getId()).orElse(null));
                })
                .filter(Objects::nonNull)
                .toList();
    }
}
