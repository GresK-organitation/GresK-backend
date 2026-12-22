package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.musicdna.domain.model.AudienceDnaInsight;
import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaRepository;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaSignals;
import com.gresk.modules.ticket.domain.model.QrCode;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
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
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetEventAudienceDnaInsightsUseCaseTest {

    @Mock private EventApi           events;
    @Mock private TicketRepository   ticketRepository;
    @Mock private MusicDnaRepository musicDnaRepository;

    private GetEventAudienceDnaInsightsUseCase useCase;

    private final EventId eventId = EventId.generate();
    private final PromoterId promoterId = PromoterId.generate();

    @BeforeEach
    void setUp() {
        useCase = new GetEventAudienceDnaInsightsUseCase(events, ticketRepository, musicDnaRepository, 20);
    }

    private Ticket usedTicketFor(UserId userId) {
        Ticket ticket = Ticket.reserve(userId.value(), eventId.value(), java.math.BigDecimal.TEN);
        ticket.confirmPayment(QrCode.of(UUID.randomUUID().toString()));
        ticket.markAsUsed();
        return ticket;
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
        List<Ticket> tickets = IntStream.range(0, 5)
                .mapToObj(i -> usedTicketFor(UserId.of(UUID.randomUUID())))
                .toList();
        when(ticketRepository.findByEventId(eventId)).thenReturn(tickets);

        AudienceDnaInsight insight = useCase.execute(eventId, promoterId.toString());

        assertFalse(insight.isSufficient());
        assertEquals(5, insight.sampleSize());
    }

    @Test
    void devuelveElAgregadoPorEncimaDelUmbral() {
        List<Ticket> tickets = IntStream.range(0, 25)
                .mapToObj(i -> usedTicketFor(UserId.of(UUID.randomUUID())))
                .toList();
        when(ticketRepository.findByEventId(eventId)).thenReturn(tickets);

        List<UserMusicDna> profiles = tickets.stream().map(t -> establishedDna(t.getUserId())).toList();
        when(musicDnaRepository.findByUserIds(tickets.stream().map(Ticket::getUserId).toList())).thenReturn(profiles);

        AudienceDnaInsight insight = useCase.execute(eventId, promoterId.toString());

        assertTrue(insight.isSufficient());
        assertEquals(25, insight.sampleSize());
    }
}
