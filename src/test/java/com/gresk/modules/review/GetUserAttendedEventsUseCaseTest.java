package com.gresk.modules.review;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.review.application.usecase.GetUserAttendedEventsUseCase;
import com.gresk.modules.review.domain.port.out.ReviewRepository;
import com.gresk.modules.review.infrastructure.web.AttendedEventResponse;
import com.gresk.modules.review.infrastructure.web.AttendedEventResponseMapper;
import com.gresk.modules.ticket.domain.model.QrCode;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.TicketId;
import com.gresk.shared.domain.id.UserId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetUserAttendedEventsUseCaseTest {

    private final TicketRepository tickets = mock(TicketRepository.class);
    private final EventApi events = mock(EventApi.class);
    private final ReviewRepository reviews = mock(ReviewRepository.class);
    private final GetUserAttendedEventsUseCase useCase =
            new GetUserAttendedEventsUseCase(tickets, events, reviews, new AttendedEventResponseMapper());

    private final UUID user = UUID.randomUUID();

    private Ticket ticketFor(String title, Instant date, TicketStatus status) {
        EventId id = EventId.generate();
        when(events.find(id.value())).thenReturn(Optional.of(new EventView(id.value(), UUID.randomUUID(), title, null,
                EventView.Status.PUBLISHED, date, Set.of(), null, null, null, 0, null, null, List.of(),
                new EventView.Ratings(0, 0, 0, 0, 0, 0, 0))));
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
