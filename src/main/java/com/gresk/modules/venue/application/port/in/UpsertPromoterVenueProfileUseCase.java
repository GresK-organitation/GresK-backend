package com.gresk.modules.venue.application.port.in;

import com.gresk.modules.venue.application.command.UpsertPromoterVenueProfileCommand;
import com.gresk.modules.venue.domain.model.PromoterVenueProfile;

/** Guarda las notas privadas de una promotora sobre una sala. */
public interface UpsertPromoterVenueProfileUseCase {

    PromoterVenueProfile execute(UpsertPromoterVenueProfileCommand command);
}
