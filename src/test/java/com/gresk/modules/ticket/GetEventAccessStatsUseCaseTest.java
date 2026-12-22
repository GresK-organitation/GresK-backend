package com.gresk.modules.ticket;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.ticket.application.usecase.EventAccessStats;
import com.gresk.modules.ticket.application.usecase.GetEventAccessStatsUseCase;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import com.gresk.shared.domain.exception.NotFoundException;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.TicketId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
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

class GetEventAccessStatsUseCaseTest {

    private final TicketRepository tickets = mock(TicketRepository.class);
    private final EventApi events = mock(EventApi.class);
    private final GetEventAccessStatsUseCase useCase = new GetEventAccessStatsUseCase(tickets, events);

    private static Ticket ticket(TicketStatus status, ZonedDateTime usedAt) {
        Ticket t = mock(Ticket.class);
        when(t.getStatus()).thenReturn(status);
        when(t.getUsedAt()).thenReturn(usedAt);
        when(t.getId()).thenReturn(new TicketId(UUID.randomUUID()));
        return t;
    }

    private void eventOwnedBy(String promoterId) {
        EventView event = new EventView(UUID.randomUUID(), UUID.fromString(promoterId), "Bolo", null, EventView.Status.PUBLISHED, null,
                Set.of(), new BigDecimal("20"), "EUR", 100, 0, null, null, List.of(), new EventView.Ratings(0, 0, 0, 0, 0, 0, 0));
        when(events.getOwned(any(), eq(UUID.fromString(promoterId)))).thenReturn(event);
    }

    @Test
    void countsSoldAndScanned_buildsFlowAndRecent_ignoringCancelled() {
        String promoter = UUID.randomUUID().toString();
        eventOwnedBy(promoter);
        ZonedDateTime now = ZonedDateTime.now();
        List<Ticket> all = List.of(
                ticket(TicketStatus.USED, now.minusMinutes(1)),
                ticket(TicketStatus.USED, now.minusMinutes(20)),
                ticket(TicketStatus.USED, null),          // usada antes de registrar la hora
                ticket(TicketStatus.PURCHASED, null),
                ticket(TicketStatus.CANCELLED, null));
        when(tickets.findByEventId(any())).thenReturn(all);

        EventAccessStats r = useCase.execute(EventId.generate().value().toString(), promoter);

        assertThat(r.sold()).isEqualTo(4);
        assertThat(r.scanned()).isEqualTo(3);
        assertThat(r.slots()).hasSize(12);
        assertThat(r.slots().stream().mapToInt(EventAccessStats.Slot::count).sum()).isEqualTo(2);
        assertThat(r.recent()).hasSize(2);
        assertThat(r.recent().get(0).at()).isAfter(r.recent().get(1).at());
    }

    @Test
    void otherPromoter_isRejected() {
        when(events.getOwned(any(), any())).thenThrow(new NotFoundException("EVENT_NOT_FOUND", "No existe"));

        assertThatThrownBy(() -> useCase.execute(EventId.generate().value().toString(), UUID.randomUUID().toString()))
                .isInstanceOf(NotFoundException.class);
    }
}
