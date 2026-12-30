package com.gresk.modules.venue.application.usecase;

import com.gresk.modules.venue.application.dto.VenueSearchResult;
import com.gresk.modules.venue.application.port.in.SearchVenuesUseCase;
import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.modules.venue.domain.port.out.PlaceSearchPort;
import com.gresk.modules.venue.domain.port.out.VenueRepository;
import com.gresk.shared.domain.PageQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Sin transacción propia: el buscador externo puede tardar y no debe retener una conexión a la base de datos. */
@Service
@RequiredArgsConstructor
public class SearchVenuesService implements SearchVenuesUseCase {

    /** Nadie lee más sugerencias: quien no encuentre la suya sigue escribiendo. */
    static final int MAX_FROM_CATALOG = 20;

    private final VenueRepository venues;
    private final PlaceSearchPort places;

    @Override
    public List<VenueSearchResult> execute(String text) {
        List<Venue> known = venues.search(text, null, PageQuery.first(MAX_FROM_CATALOG)).content();
        Set<String> knownPlaces = known.stream().map(Venue::getExternalPlaceId).filter(Objects::nonNull).collect(Collectors.toSet());
        return Stream.concat(
                known.stream().map(VenueSearchResult::of),
                places.search(text).stream().filter(place -> !knownPlaces.contains(place.externalPlaceId())).map(VenueSearchResult::of)
        ).toList();
    }
}
