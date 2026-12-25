package com.gresk.modules.venue.infrastructure.web.dto;

import com.gresk.modules.venue.application.dto.VenueSearchResult;

import java.util.UUID;

/** Con {@code alreadyInCatalog = false} es un sitio de Google Places y {@code existingVenueId} es {@code null}. */
public record VenueSearchResultResponse(UUID existingVenueId, String externalPlaceId, String name, String street, String city,
                                        String country, Double latitude, Double longitude, boolean alreadyInCatalog) {

    public static VenueSearchResultResponse from(VenueSearchResult result) {
        return new VenueSearchResultResponse(result.existingVenueId(), result.externalPlaceId(), result.name(), result.street(),
                result.city(), result.country(), result.latitude(), result.longitude(), result.alreadyInCatalog());
    }
}
