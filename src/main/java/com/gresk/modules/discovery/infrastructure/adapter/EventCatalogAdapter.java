package com.gresk.modules.discovery.infrastructure.adapter;

import com.gresk.modules.discovery.domain.port.out.EventCatalogPort;
import com.gresk.modules.discovery.domain.port.out.PastEventInfo;
import com.gresk.modules.discovery.domain.port.out.UpcomingEventInfo;
import com.gresk.modules.event.api.EventCatalogApi;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/** Lookup de solo lectura al módulo `event` para la actividad en vivo de un artista. */
@Component
@RequiredArgsConstructor
public class EventCatalogAdapter implements EventCatalogPort {

    private final EventCatalogApi events;

    @Override
    public Optional<UpcomingEventInfo> findNextUpcomingEvent(ArtistId artistId) {
        return events.findNextOfArtist(artistId.value()).map(event -> new UpcomingEventInfo(
                event.id().toString(), event.title(), event.date(), event.city(), event.venueName()));
    }

    @Override
    public List<PastEventInfo> findPastEvents(ArtistId artistId, int limit) {
        return events.findPastOfArtist(artistId.value(), limit).stream().map(event -> new PastEventInfo(
                event.id().toString(), event.title(), event.date(), event.city(), event.venueName())).toList();
    }

    @Override
    public boolean hasEverHadEvents(ArtistId artistId) {
        return events.hasEvents(artistId.value());
    }
}
