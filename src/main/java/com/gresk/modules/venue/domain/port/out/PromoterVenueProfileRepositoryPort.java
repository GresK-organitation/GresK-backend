package com.gresk.modules.venue.domain.port.out;

import com.gresk.shared.domain.id.PromoterId;
import com.gresk.modules.venue.domain.model.PromoterVenueProfile;
import com.gresk.shared.domain.id.VenueId;

import java.util.Optional;

public interface PromoterVenueProfileRepositoryPort {
    PromoterVenueProfile save(PromoterVenueProfile profile);
    Optional<PromoterVenueProfile> findByPromoterAndVenue(PromoterId promoterId, VenueId venueId);
}
