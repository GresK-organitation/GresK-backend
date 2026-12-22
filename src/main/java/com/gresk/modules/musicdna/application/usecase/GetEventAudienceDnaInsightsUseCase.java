package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.musicdna.domain.model.AudienceDnaAggregator;
import com.gresk.modules.musicdna.domain.model.AudienceDnaInsight;
import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaRepository;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.UserId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Perfil de audiencia (B2B): promedio del ADN Musical de los asistentes
 * verificados (ticket USED) a un evento, para que la promotora entienda a
 * su público. Protegido por k-anonimato: por debajo de
 * {@code gresk.musicdna.b2b-min-sample-size} no se devuelve ningún
 * agregado, para que no se pueda re-identificar a un asistente concreto.
 */
@Service
public class GetEventAudienceDnaInsightsUseCase {

    private final EventApi events;
    private final TicketRepository   ticketRepository;
    private final MusicDnaRepository musicDnaRepository;
    private final int                minSampleSize;

    public GetEventAudienceDnaInsightsUseCase(
            EventApi events,
            TicketRepository ticketRepository,
            MusicDnaRepository musicDnaRepository,
            @Value("${gresk.musicdna.b2b-min-sample-size}") int minSampleSize) {
        this.events = events;
        this.ticketRepository = ticketRepository;
        this.musicDnaRepository = musicDnaRepository;
        this.minSampleSize = minSampleSize;
    }

    public AudienceDnaInsight execute(EventId eventId, String promoterId) {
        events.getOwned(eventId.value(), UUID.fromString(promoterId));

        List<UserId> attendeeIds = ticketRepository.findByEventId(eventId).stream()
                .filter(ticket -> ticket.getStatus() == TicketStatus.USED)
                .map(Ticket::getUserId)
                .toList();

        if (attendeeIds.size() < minSampleSize) {
            return AudienceDnaInsight.insufficientData(attendeeIds.size());
        }

        List<UserMusicDna> profiles = musicDnaRepository.findByUserIds(attendeeIds);
        if (profiles.size() < minSampleSize) {
            return AudienceDnaInsight.insufficientData(profiles.size());
        }

        return new AudienceDnaInsight(profiles.size(), AudienceDnaAggregator.average(profiles));
    }
}
