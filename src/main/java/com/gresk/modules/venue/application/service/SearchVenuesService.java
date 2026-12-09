package com.gresk.modules.venue.application.service;

import com.gresk.modules.venue.application.port.in.SearchVenuesUseCase;
import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.modules.venue.domain.port.out.VenueGeocodingPort;
import com.gresk.modules.venue.domain.port.out.VenueRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Combina el catálogo interno con sugerencias de Google Places, para que el promotor vea primero
 * los recintos que ya existen en Gresk (evita duplicar altas) antes de crear uno nuevo.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SearchVenuesService implements SearchVenuesUseCase {

    private final VenueRepositoryPort venueRepository;
    private final VenueGeocodingPort geocodingPort;

    @Override
    public List<VenueSearchResult> execute(String query) {
        List<Venue> existingVenues = venueRepository.search(query);
        Set<String> matchedPlaceIds = new HashSet<>();

        List<VenueSearchResult> results = new ArrayList<>();
        for (Venue venue : existingVenues) {
            if (venue.getExternalPlaceId() != null) {
                matchedPlaceIds.add(venue.getExternalPlaceId());
            }
            results.add(new VenueSearchResult(
                    venue.getId().toString(), venue.getExternalPlaceId(), venue.getName(),
                    venue.getAddress().street(), venue.getAddress().city().value(), venue.getAddress().country(),
                    venue.getCoordinates() != null ? venue.getCoordinates().latitude() : null,
                    venue.getCoordinates() != null ? venue.getCoordinates().longitude() : null,
                    true));
        }

        for (var candidate : geocodingPort.autocomplete(query)) {
            if (matchedPlaceIds.contains(candidate.externalPlaceId())) {
                continue;
            }
            results.add(new VenueSearchResult(
                    null, candidate.externalPlaceId(), candidate.name(), candidate.street(), candidate.city(),
                    candidate.country(), candidate.latitude(), candidate.longitude(), false));
        }
        return results;
    }
}
