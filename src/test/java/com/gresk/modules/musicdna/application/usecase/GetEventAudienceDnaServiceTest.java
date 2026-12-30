package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.musicdna.domain.model.AudienceDnaInsight;
import com.gresk.modules.musicdna.domain.model.MusicDnaFixtures;
import com.gresk.modules.ticket.api.TicketApi;
import com.gresk.shared.domain.exception.NotFoundException;
import com.gresk.shared.domain.id.UserId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class GetEventAudienceDnaServiceTest {

    private static final UUID EVENT = UUID.randomUUID();
    private static final UUID PROMOTER = UUID.randomUUID();

    private final InMemoryMusicDna db = new InMemoryMusicDna();
    private final EventApi events = mock(EventApi.class);
    private final TicketApi tickets = mock(TicketApi.class);
    private final GetEventAudienceDnaService service = new GetEventAudienceDnaService(events, tickets, db, 2);

    @Test
    void soloCuentaQuienHaEntradoYTieneAdn() {
        UUID ana = UUID.randomUUID();
        UUID luis = UUID.randomUUID();
        when(tickets.findAttendees(EVENT)).thenReturn(List.of(ana, luis, UUID.randomUUID()));
        db.save(MusicDnaFixtures.dna(UserId.of(ana), 3));
        db.save(MusicDnaFixtures.dna(UserId.of(UUID.randomUUID()), 3));
        assertThat(service.execute(EVENT, PROMOTER)).isEqualTo(new AudienceDnaInsight(1, Map.of()));

        db.save(MusicDnaFixtures.dna(UserId.of(luis), 3));
        assertThat(service.execute(EVENT, PROMOTER).isSufficient()).isTrue();
    }

    @Test
    void unConciertoAjenoNoExiste() {
        when(events.getOwned(EVENT, PROMOTER)).thenThrow(new NotFoundException("EVENT_NOT_FOUND", "No existe"));
        assertThatThrownBy(() -> service.execute(EVENT, PROMOTER)).isInstanceOf(NotFoundException.class);
        verifyNoInteractions(tickets);
    }
}
