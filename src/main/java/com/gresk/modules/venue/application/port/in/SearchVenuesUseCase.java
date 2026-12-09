package com.gresk.modules.venue.application.port.in;

import java.util.List;

public interface SearchVenuesUseCase {

    List<VenueSearchResult> execute(String query);

    /** {@code existingVenueId} es null si aún no está en el catálogo de Gresk (solo Google Places). */
    record VenueSearchResult(
            String existingVenueId,
            String externalPlaceId,
            String name,
            String street,
            String city,
            String country,
            Double latitude,
            Double longitude,
            boolean alreadyInCatalog
    ) {
    }
}
