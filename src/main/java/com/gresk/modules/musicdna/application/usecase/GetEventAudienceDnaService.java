package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.musicdna.application.port.in.GetEventAudienceDnaUseCase;
import com.gresk.modules.musicdna.domain.model.AudienceDnaInsight;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaRepository;
import com.gresk.modules.ticket.api.TicketApi;
import com.gresk.shared.domain.id.UserId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class GetEventAudienceDnaService implements GetEventAudienceDnaUseCase {

    private final EventApi events;
    private final TicketApi tickets;
    private final MusicDnaRepository musicDna;
    private final int minSampleSize;

    public GetEventAudienceDnaService(EventApi events, TicketApi tickets, MusicDnaRepository musicDna,
                                      @Value("${gresk.musicdna.b2b-min-sample-size}") int minSampleSize) {
        this.events = events;
        this.tickets = tickets;
        this.musicDna = musicDna;
        this.minSampleSize = minSampleSize;
    }

    @Override
    public AudienceDnaInsight execute(UUID eventId, UUID promoterId) {
        events.getOwned(eventId, promoterId);
        List<UserId> attendees = tickets.findAttendees(eventId).stream().map(UserId::of).toList();
        return AudienceDnaInsight.of(musicDna.findByUserIds(attendees), minSampleSize);
    }
}
