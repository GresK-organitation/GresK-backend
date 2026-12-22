package com.gresk.modules.venue.application.dto;

import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.modules.venue.domain.port.out.PlaceSearchPort.Place;

import java.util.UUID;

/** Una sala del catálogo, o un sitio que aún no está en él ({@code existingVenueId} es {@code null}). */
public record VenueSearchResult(UUID existingVenueId, String externalPlaceId, String name, String street, String city, String country,
                                Double latitude, Double longitude) {

    public static VenueSearchResult of(Venue venue) {
        var coordinates = venue.getCoordinates();
        return new VenueSearchResult(venue.getId().value(), venue.getExternalPlaceId(), venue.getName(), venue.getAddress().street(),
                venue.getAddress().city().value(), venue.getAddress().country(),
                coordinates == null ? null : coordinates.latitude(), coordinates == null ? null : coordinates.longitude());
    }

    public static VenueSearchResult of(Place place) {
        return new VenueSearchResult(null, place.externalPlaceId(), place.name(), place.street(), place.city(), place.country(),
                place.latitude(), place.longitude());
    }

    public boolean alreadyInCatalog() {
        return existingVenueId != null;
    }
}
