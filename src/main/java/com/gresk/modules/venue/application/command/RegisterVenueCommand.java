package com.gresk.modules.venue.application.command;

public record RegisterVenueCommand(
        String requesterId,
        boolean requesterIsAdmin,
        String name,
        String street,
        String city,
        String country,
        Double latitude,
        Double longitude,
        String externalPlaceId
) {
}
