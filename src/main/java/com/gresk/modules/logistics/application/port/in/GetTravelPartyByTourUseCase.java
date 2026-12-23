package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.TravelParty;

import java.util.UUID;

public interface GetTravelPartyByTourUseCase {

    TravelParty execute(UUID tourId, UUID promoterId);
}
