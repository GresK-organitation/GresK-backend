package com.gresk.modules.ticket;

import com.gresk.modules.event.domain.model.Capacity;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.modules.ticket.application.usecase.EventAccessStats;
import com.gresk.modules.ticket.application.usecase.GetEventAccessStatsUseCase;
import com.gresk.modules.ticket.domain.exception.UnauthorizedTicketAccessException;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketId;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import org.junit.jupiter.api.Test;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetEventAccessStatsUseCaseTest {

    private final TicketRepository tickets = mock(TicketRepository.class);
    private final EventRepository events = mock(EventRepository.class);
    private final GetEventAccessStatsUseCase useCase = new GetEventAccessStatsUseCase(tickets, events);

    private static Ticket ticket(TicketStatus status, ZonedDateTime usedAt) {
        Ticket t = mock(Ticket.class);
        when(t.getStatus()).thenReturn(status);
        when(t.getUsedAt()).thenReturn(usedAt);
        when(t.getId()).thenReturn(new TicketId(UUID.randomUUID()));
        return t;
    }

    private void eventOwnedBy(String promoterId) {
        Event e = mock(Event.class);
        when(e.getPromoterId()).thenReturn(PromoterId.of(promoterId));
        when(e.getCapacity()).thenReturn(Capacity.of(100));
        when(events.findById(any())).thenReturn(Optional.of(e));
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
        eventOwnedBy(UUID.randomUUID().toString());

        assertThatThrownBy(() -> useCase.execute(EventId.generate().value().toString(), UUID.randomUUID().toString()))
                .isInstanceOf(UnauthorizedTicketAccessException.class);
    }
}
