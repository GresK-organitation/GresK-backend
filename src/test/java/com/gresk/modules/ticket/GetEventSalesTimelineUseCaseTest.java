package com.gresk.modules.ticket;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.ticket.application.usecase.EventSalesTimeline;
import com.gresk.modules.ticket.application.usecase.GetEventSalesTimelineUseCase;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import com.gresk.shared.domain.exception.NotFoundException;
import com.gresk.shared.domain.id.EventId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetEventSalesTimelineUseCaseTest {

    private static final ZoneId MADRID = ZoneId.of("Europe/Madrid");

    private final TicketRepository tickets = mock(TicketRepository.class);
    private final EventApi events = mock(EventApi.class);
    private final GetEventSalesTimelineUseCase useCase = new GetEventSalesTimelineUseCase(tickets, events);

    private static Ticket ticket(LocalDate day, TicketStatus status) {
        Ticket t = mock(Ticket.class);
        when(t.getStatus()).thenReturn(status);
        when(t.getPurchasedAt()).thenReturn(day.atTime(12, 0).atZone(MADRID));
        return t;
    }

    private void eventOwnedBy(String promoterId) {
        EventView event = new EventView(UUID.randomUUID(), UUID.fromString(promoterId), "Bolo", null, EventView.Status.PUBLISHED, null,
                Set.of(), new BigDecimal("20"), "EUR", 100, 0, null, null, List.of(), new EventView.Ratings(0, 0, 0, 0, 0, 0, 0));
        when(events.getOwned(any(), eq(UUID.fromString(promoterId)))).thenReturn(event);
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
    void revenueUsesWhatEachTicketPaid_notTheCurrentPrice() {
        String promoter = UUID.randomUUID().toString();
        eventOwnedBy(promoter); // precio original: 20
        LocalDate today = ZonedDateTime.now(MADRID).toLocalDate();
        Ticket full = ticket(today.minusDays(3), TicketStatus.PURCHASED);
        Ticket cut = ticket(today, TicketStatus.PURCHASED);
        Ticket cutToo = ticket(today, TicketStatus.USED);
        Ticket cancelled = ticket(today, TicketStatus.CANCELLED);
        when(full.getPricePaid()).thenReturn(new BigDecimal("20.00"));
        when(cut.getPricePaid()).thenReturn(new BigDecimal("12.50"));
        when(cutToo.getPricePaid()).thenReturn(new BigDecimal("12.5"));
        when(cancelled.getPricePaid()).thenReturn(new BigDecimal("12.50"));
        when(tickets.findByEventId(any())).thenReturn(List.of(full, cut, cutToo, cancelled));

        EventSalesTimeline r = useCase.execute(EventId.generate().value().toString(), promoter);

        assertThat(r.revenue()).isEqualByComparingTo("45");
        assertThat(r.prices()).extracting(EventSalesTimeline.PriceTier::sold).containsExactly(1, 2);
        assertThat(r.prices().get(1).revenue()).isEqualByComparingTo("25");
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
        when(events.getOwned(any(), any())).thenThrow(new NotFoundException("EVENT_NOT_FOUND", "No existe"));

        assertThatThrownBy(() -> useCase.execute(EventId.generate().value().toString(), UUID.randomUUID().toString()))
                .isInstanceOf(NotFoundException.class);
    }
}
