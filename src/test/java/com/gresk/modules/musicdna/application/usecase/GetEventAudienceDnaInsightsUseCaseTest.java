package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.musicdna.domain.model.AudienceDnaInsight;
import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaRepository;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaSignals;
import com.gresk.modules.ticket.api.TicketApi;
import com.gresk.shared.domain.exception.NotFoundException;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetEventAudienceDnaInsightsUseCaseTest {

    @Mock private EventApi           events;
    @Mock private TicketApi          tickets;
    @Mock private MusicDnaRepository musicDnaRepository;

    private GetEventAudienceDnaInsightsUseCase useCase;

    private final EventId eventId = EventId.generate();
    private final PromoterId promoterId = PromoterId.generate();

    @BeforeEach
    void setUp() {
        useCase = new GetEventAudienceDnaInsightsUseCase(events, tickets, musicDnaRepository, 20);
    }

    private UserMusicDna establishedDna(UserId userId) {
        MusicDnaSignals signals = new MusicDnaSignals(8, 2, 5, 2, 3, 3, 3, 2, 0,
                LocalDate.now().minusYears(1), Instant.now().minusSeconds(3600));
        return UserMusicDna.calculate(userId, signals);
    }

    @Test
    void siElEventoNoExisteOEsDeOtraPromotora_responde404() {
        when(events.getOwned(eventId.value(), promoterId.value())).thenThrow(new NotFoundException("EVENT_NOT_FOUND", "No existe"));

        assertThrows(NotFoundException.class, () -> useCase.execute(eventId, promoterId.toString()));
    }

    @Test
    void devuelveDatosInsuficientesPorDebajoDelUmbral() {
        List<UUID> attendees = Stream.generate(UUID::randomUUID).limit(5).toList();
        when(tickets.findAttendees(eventId.value())).thenReturn(attendees);

        AudienceDnaInsight insight = useCase.execute(eventId, promoterId.toString());

        assertFalse(insight.isSufficient());
        assertEquals(5, insight.sampleSize());
    }

    @Test
    void devuelveElAgregadoPorEncimaDelUmbral() {
        List<UUID> attendees = Stream.generate(UUID::randomUUID).limit(25).toList();
        when(tickets.findAttendees(eventId.value())).thenReturn(attendees);

        List<UserMusicDna> profiles = attendees.stream().map(id -> establishedDna(UserId.of(id))).toList();
        when(musicDnaRepository.findByUserIds(attendees.stream().map(UserId::of).toList())).thenReturn(profiles);

        AudienceDnaInsight insight = useCase.execute(eventId, promoterId.toString());

        assertTrue(insight.isSufficient());
        assertEquals(25, insight.sampleSize());
    }
}
