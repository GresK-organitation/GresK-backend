package com.gresk.modules.overview.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.artist.api.ArtistView;
import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Quién toca en cada concierto. */
@Component
@RequiredArgsConstructor
class LineUps {

    private final EventApi events;
    private final ArtistApi artists;

    /**
     * Los nombres de los artistas de cada evento, en el orden del cartel. El evento que no existe no aparece.
     *
     * @param eventIds puede tener {@code null}: se ignoran
     */
    Map<UUID, List<String>> namesByEvent(Stream<UUID> eventIds) {
        List<UUID> known = eventIds.filter(Objects::nonNull).distinct().toList();
        if (known.isEmpty()) return Map.of();
        Map<UUID, EventView> found = events.findAll(known);
        List<UUID> artistIds = found.values().stream().flatMap(event -> event.artistIds().stream()).distinct().toList();
        Map<UUID, String> names = artists.findAll(artistIds).stream().collect(Collectors.toMap(ArtistView::id, ArtistView::name));
        return found.values().stream().collect(Collectors.toMap(EventView::id,
                event -> event.artistIds().stream().map(names::get).filter(Objects::nonNull).toList()));
    }
}
