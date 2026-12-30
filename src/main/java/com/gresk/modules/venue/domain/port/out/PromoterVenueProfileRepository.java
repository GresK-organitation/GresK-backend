package com.gresk.modules.venue.domain.port.out;

import com.gresk.modules.venue.domain.model.PromoterVenueProfile;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.VenueId;

import java.util.Optional;

/** Notas privadas de cada promotora sobre las salas: como mucho una ficha por promotora y sala. */
public interface PromoterVenueProfileRepository {

    PromoterVenueProfile save(PromoterVenueProfile profile);

    Optional<PromoterVenueProfile> findByPromoterAndVenue(PromoterId promoterId, VenueId venueId);
}
