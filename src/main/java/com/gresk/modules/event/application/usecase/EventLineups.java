package com.gresk.modules.event.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.artist.api.ArtistView;
import com.gresk.modules.event.application.dto.EventDetails;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.shared.domain.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Añade a los eventos los artistas de su cartel, con una sola consulta para toda la lista. */
@Component
@RequiredArgsConstructor
class EventLineups {

    private final ArtistApi artists;

    EventDetails of(Event event) {
        return toDetails(event, byId(List.of(event)));
    }

    PageResult<EventDetails> of(PageResult<Event> events) {
        Map<UUID, ArtistView> byId = byId(events.content());
        return events.map(event -> toDetails(event, byId));
    }

    private Map<UUID, ArtistView> byId(List<Event> events) {
        Set<UUID> ids = events.stream().flatMap(event -> event.getArtistIds().stream()).collect(Collectors.toSet());
        return artists.findAll(ids).stream().collect(Collectors.toMap(ArtistView::id, Function.identity()));
    }

    private static EventDetails toDetails(Event event, Map<UUID, ArtistView> byId) {
        return new EventDetails(event, event.getArtistIds().stream().map(byId::get).filter(Objects::nonNull).toList());
    }
}
