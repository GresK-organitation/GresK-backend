package com.gresk.modules.venue.application.port.in;

import com.gresk.modules.venue.application.command.UpsertPromoterVenueProfileCommand;
import com.gresk.modules.venue.domain.model.PromoterVenueProfile;

public interface UpsertPromoterVenueProfileUseCase {
    PromoterVenueProfile execute(UpsertPromoterVenueProfileCommand command);
}
