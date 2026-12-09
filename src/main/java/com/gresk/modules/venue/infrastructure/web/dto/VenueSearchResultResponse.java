package com.gresk.modules.venue.infrastructure.web.dto;

public record VenueSearchResultResponse(
        String existingVenueId,
        String externalPlaceId,
        String name,
        String street,
        String city,
        String country,
        Double latitude,
        Double longitude,
        boolean alreadyInCatalog
) {}
