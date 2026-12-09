package com.gresk.modules.discovery.infrastructure.adapter;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.port.out.EventCatalogPort;
import com.gresk.modules.discovery.domain.port.out.PastEventInfo;
import com.gresk.modules.discovery.domain.port.out.UpcomingEventInfo;
import com.gresk.modules.event.domain.model.EventStatus;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.port.out.EventFilter;
import com.gresk.modules.event.domain.port.out.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Lookup de solo lectura al módulo `event` para la actividad en vivo de un artista. */
@Component
@RequiredArgsConstructor
public class EventCatalogAdapter implements EventCatalogPort {

    private final EventRepository eventRepository;

    @Override
    public Optional<UpcomingEventInfo> findNextUpcomingEvent(ArtistId artistId) {
        EventFilter filter = EventFilter.forArtist(artistId.value(), Instant.now());
        PageRequest pageRequest = PageRequest.of(0, 1, Sort.by(Sort.Direction.ASC, "eventDate"));
        List<Event> events = eventRepository.findAll(filter, pageRequest);
        return events.stream().findFirst().map(this::toInfo);
    }

    @Override
    public List<PastEventInfo> findPastEvents(ArtistId artistId, int limit) {
        EventFilter filter = EventFilter.pastForArtist(artistId.value(), Instant.now());
        PageRequest pageRequest = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "eventDate"));
        return eventRepository.findAll(filter, pageRequest).stream()
                .filter(e -> e.getStatus() != EventStatus.DRAFT && e.getStatus() != EventStatus.CANCELLED)
                .map(this::toPastInfo)
                .toList();
    }

    @Override
    public boolean hasEverHadEvents(ArtistId artistId) {
        EventFilter filter = new EventFilter(
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.of(artistId.value())
        );
        return eventRepository.count(filter) > 0;
    }

    private UpcomingEventInfo toInfo(Event event) {
        String city  = event.getVenueSnapshot() != null ? event.getVenueSnapshot().city()      : null;
        String venue = event.getVenueSnapshot() != null ? event.getVenueSnapshot().venueName() : null;
        return new UpcomingEventInfo(event.getId().toString(), event.getTitle(), event.getEventDate(), city, venue);
    }

    private PastEventInfo toPastInfo(Event event) {
        String city  = event.getVenueSnapshot() != null ? event.getVenueSnapshot().city()      : null;
        String venue = event.getVenueSnapshot() != null ? event.getVenueSnapshot().venueName() : null;
        return new PastEventInfo(event.getId().toString(), event.getTitle(), event.getEventDate(), city, venue);
    }
}
