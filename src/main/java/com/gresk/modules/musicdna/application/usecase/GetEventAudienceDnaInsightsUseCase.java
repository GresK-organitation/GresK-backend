package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.event.domain.exception.EventNotFoundException;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.modules.musicdna.domain.exception.MusicDnaEventNotOwnedException;
import com.gresk.modules.musicdna.domain.model.AudienceDnaAggregator;
import com.gresk.modules.musicdna.domain.model.AudienceDnaInsight;
import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaRepository;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import com.gresk.modules.user.domain.model.UserId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Perfil de audiencia (B2B): promedio del ADN Musical de los asistentes
 * verificados (ticket USED) a un evento, para que la promotora entienda a
 * su público. Protegido por k-anonimato: por debajo de
 * {@code gresk.musicdna.b2b-min-sample-size} no se devuelve ningún
 * agregado, para que no se pueda re-identificar a un asistente concreto.
 */
@Service
public class GetEventAudienceDnaInsightsUseCase {

    private final EventRepository    eventRepository;
    private final TicketRepository   ticketRepository;
    private final MusicDnaRepository musicDnaRepository;
    private final int                minSampleSize;

    public GetEventAudienceDnaInsightsUseCase(
            EventRepository eventRepository,
            TicketRepository ticketRepository,
            MusicDnaRepository musicDnaRepository,
            @Value("${gresk.musicdna.b2b-min-sample-size}") int minSampleSize) {
        this.eventRepository = eventRepository;
        this.ticketRepository = ticketRepository;
        this.musicDnaRepository = musicDnaRepository;
        this.minSampleSize = minSampleSize;
    }

    public AudienceDnaInsight execute(EventId eventId, String promoterId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException(eventId.toString()));

        if (!event.getPromoterId().equals(PromoterId.of(promoterId))) {
            throw new MusicDnaEventNotOwnedException();
        }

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
