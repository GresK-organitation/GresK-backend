package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.api.EventRatingApi;
import com.gresk.modules.event.domain.exception.EventNotFoundException;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.event.domain.port.out.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** Lee el evento con bloqueo: dos reseñas a la vez se suman las dos en vez de chocar. */
@Service
@RequiredArgsConstructor
@Transactional
public class EventRatingService implements EventRatingApi {

    private final EventRepository eventRepository;

    @Override
    public void addRating(UUID eventId, int artist, int sound, int ambience, int venue, int setlist, int overall) {
        Event event = find(eventId);
        event.addRating(artist, sound, ambience, venue, setlist, overall);
        eventRepository.save(event);
    }

    @Override
    public void replaceStats(UUID eventId, int reviewCount, double avgOverall, double avgArtist, double avgSound,
                             double avgAmbience, double avgVenue, double avgSetlist) {
        Event event = find(eventId);
        event.replaceRatingStats(reviewCount, avgOverall, avgArtist, avgSound, avgAmbience, avgVenue, avgSetlist);
        eventRepository.save(event);
    }

    private Event find(UUID eventId) {
        return eventRepository.findByIdForUpdate(new EventId(eventId))
                .orElseThrow(() -> new EventNotFoundException(eventId.toString()));
    }
}
