package com.gresk.modules.venue.application.port.in;

import com.gresk.modules.venue.domain.model.PromoterVenueProfile;

import java.util.UUID;

/** Las notas privadas de una promotora sobre una sala. */
public interface GetPromoterVenueProfileUseCase {

    PromoterVenueProfile execute(UUID promoterId, UUID venueId);
}
