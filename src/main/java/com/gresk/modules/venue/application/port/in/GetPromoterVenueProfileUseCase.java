package com.gresk.modules.venue.application.port.in;

import com.gresk.modules.venue.domain.model.PromoterVenueProfile;

public interface GetPromoterVenueProfileUseCase {
    PromoterVenueProfile execute(String promoterId, String venueId);
}
