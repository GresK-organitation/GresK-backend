package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.TravelParty;

import java.util.UUID;

public interface CreateTravelPartyUseCase {

    /** @throws TravelPartyAlreadyExistsException si la gira ya tiene uno */
    TravelParty execute(UUID tourId, UUID promoterId);
}
