package com.gresk.modules.venue.infrastructure.web.dto;

import com.gresk.modules.venue.domain.model.Venue;

import java.util.UUID;

/** Lo que cualquiera puede saber de una sala. Sin su ficha técnica, que es para quien produce. */
public record VenueSummaryResponse(UUID id, String name, String street, String city) {

    public static VenueSummaryResponse from(Venue venue) {
        return new VenueSummaryResponse(venue.getId().value(), venue.getName(), venue.getAddress().street(),
                venue.getAddress().city().value());
    }
}
