package com.gresk.modules.review;

import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.modules.review.application.usecase.GetUserAttendedEventsUseCase;
import com.gresk.modules.review.domain.port.out.ReviewRepository;
import com.gresk.modules.review.infrastructure.web.AttendedEventResponse;
import com.gresk.modules.review.infrastructure.web.AttendedEventResponseMapper;
import com.gresk.modules.ticket.domain.model.QrCode;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketId;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import com.gresk.modules.user.domain.model.UserId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetUserAttendedEventsUseCaseTest {

    private final TicketRepository tickets = mock(TicketRepository.class);
    private final EventRepository  events  = mock(EventRepository.class);
    private final ReviewRepository reviews = mock(ReviewRepository.class);
    private final GetUserAttendedEventsUseCase useCase =
            new GetUserAttendedEventsUseCase(tickets, events, reviews, new AttendedEventResponseMapper());

    private final UUID user = UUID.randomUUID();

    private Ticket ticketFor(String title, Instant date, TicketStatus status) {
        Event event = Event.create(title, PromoterId.of(UUID.randomUUID().toString())).withEventDate(date);
        EventId id = event.getId();
        when(events.findById(id)).thenReturn(Optional.of(event));
        return Ticket.reconstitute(TicketId.generate(), UserId.of(user), id, mock(QrCode.class),
                status, ZonedDateTime.now(), null, BigDecimal.TEN);
    }

    @Test
    void soloCuentaConciertosEmpezadosConEntradaValida() {
        Instant past = Instant.now().minus(Duration.ofDays(3));
        Instant future = Instant.now().plus(Duration.ofDays(3));
        List<Ticket> mine = List.of(
                ticketFor("Escaneado", past, TicketStatus.USED),
                ticketFor("Sin escanear", past, TicketStatus.PURCHASED),
                ticketFor("Entrada anulada", past, TicketStatus.CANCELLED),
                ticketFor("Futuro", future, TicketStatus.PURCHASED));
        when(tickets.findByUserId(any())).thenReturn(mine);
        when(reviews.findByTicketId(any())).thenReturn(Optional.empty());

        List<AttendedEventResponse> result = useCase.execute(user);

        assertThat(result).extracting(AttendedEventResponse::title).containsExactly("Escaneado", "Sin escanear");
        assertThat(result).extracting(AttendedEventResponse::checkedIn).containsExactly(true, false);
    }
}
