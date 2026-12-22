package com.gresk.modules.venue.application.port.in;

import com.gresk.modules.venue.domain.model.Venue;

import java.util.UUID;

/** La ficha de una sala. */
public interface GetVenueUseCase {

    Venue execute(UUID venueId);
}
