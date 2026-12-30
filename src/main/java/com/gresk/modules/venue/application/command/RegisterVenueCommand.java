package com.gresk.modules.venue.application.command;

import com.gresk.modules.venue.domain.model.VenueEditor;

public record RegisterVenueCommand(
        VenueEditor editor,
        String name,
        String street,
        String city,
        String country,
        Double latitude,
        Double longitude,
        String externalPlaceId
) {
}
