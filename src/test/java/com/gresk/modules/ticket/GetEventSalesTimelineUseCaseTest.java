package com.gresk.modules.ticket;

import com.gresk.modules.event.domain.model.Capacity;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.event.domain.model.Price;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.modules.ticket.application.usecase.EventSalesTimeline;
import com.gresk.modules.ticket.application.usecase.GetEventSalesTimelineUseCase;
import com.gresk.modules.ticket.domain.exception.UnauthorizedTicketAccessException;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetEventSalesTimelineUseCaseTest {

    private static final ZoneId MADRID = ZoneId.of("Europe/Madrid");

    private final TicketRepository tickets = mock(TicketRepository.class);
    private final EventRepository events = mock(EventRepository.class);
    private final GetEventSalesTimelineUseCase useCase = new GetEventSalesTimelineUseCase(tickets, events);

    private static Ticket ticket(LocalDate day, TicketStatus status) {
        Ticket t = mock(Ticket.class);
        when(t.getStatus()).thenReturn(status);
        when(t.getPurchasedAt()).thenReturn(day.atTime(12, 0).atZone(MADRID));
        return t;
    }

    private Event eventOwnedBy(String promoterId) {
        Event e = mock(Event.class);
        when(e.getPromoterId()).thenReturn(PromoterId.of(promoterId));
        when(e.getCapacity()).thenReturn(Capacity.of(100));
        when(e.getPrice()).thenReturn(Price.of(20));
        when(events.findById(any())).thenReturn(Optional.of(e));
        return e;
    }

    @Test
    void groupsByDay_fillsGapsWithZero_andIgnoresCancelled() {
        String promoter = UUID.randomUUID().toString();
        eventOwnedBy(promoter);
        LocalDate today = ZonedDateTime.now(MADRID).toLocalDate();
        List<Ticket> all = List.of(
                ticket(today.minusDays(2), TicketStatus.PURCHASED),
                ticket(today.minusDays(2), TicketStatus.USED),
                ticket(today.minusDays(2), TicketStatus.CANCELLED),
                ticket(today, TicketStatus.PURCHASED));
        when(tickets.findByEventId(any())).thenReturn(all);

        EventSalesTimeline r = useCase.execute(EventId.generate().value().toString(), promoter);

        assertThat(r.totalSold()).isEqualTo(3);
        assertThat(r.days()).extracting(EventSalesTimeline.Day::sold).containsExactly(2, 0, 1);
        assertThat(r.days()).extracting(EventSalesTimeline.Day::cumulative).containsExactly(2, 2, 3);
    }

    @Test
    void noSales_returnsEmptyDays() {
        String promoter = UUID.randomUUID().toString();
        eventOwnedBy(promoter);
        when(tickets.findByEventId(any())).thenReturn(List.of());

        EventSalesTimeline r = useCase.execute(EventId.generate().value().toString(), promoter);

        assertThat(r.days()).isEmpty();
        assertThat(r.totalSold()).isZero();
    }

    @Test
    void otherPromoter_isRejected() {
        eventOwnedBy(UUID.randomUUID().toString());

        assertThatThrownBy(() -> useCase.execute(EventId.generate().value().toString(), UUID.randomUUID().toString()))
                .isInstanceOf(UnauthorizedTicketAccessException.class);
    }
}
