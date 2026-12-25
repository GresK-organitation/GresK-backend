package com.gresk.modules.event.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.event.application.dto.EventDetails;
import com.gresk.modules.event.application.port.in.ListEventsUseCase;
import com.gresk.modules.event.application.query.ListEventsQuery;
import com.gresk.modules.event.domain.model.EventStatus;
import com.gresk.modules.event.domain.port.out.EventFilter;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListEventsService implements ListEventsUseCase {

    /** Artistas que se consideran al buscar por nombre: con más coincidencias, el texto no distingue nada. */
    private static final int MAX_ARTISTS = 1000;

    private final EventRepository events;
    private final ArtistApi artists;
    private final EventLineups lineups;

    @Override
    public PageResult<EventDetails> execute(ListEventsQuery query) {
        String text = blankToNull(query.text());
        String artistName = blankToNull(query.artistName());
        EventFilter filter = new EventFilter(Set.of(EventStatus.PUBLISHED),
                query.genre() != null ? MusicGenre.parseAll(List.of(query.genre())).iterator().next() : null,
                query.city(), query.dateFrom(), query.dateTo(), query.minPrice(), query.maxPrice(),
                artistName != null ? artists.findIdsByName(artistName, MAX_ARTISTS) : null,
                text, text != null ? artists.findIdsByName(text, MAX_ARTISTS) : null);
        return lineups.of(events.search(filter, query.page()));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
