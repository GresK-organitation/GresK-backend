package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.Itinerary;

import java.util.UUID;

public interface CreateItineraryUseCase {

    /** @throws ItineraryAlreadyExistsException si la gira ya tiene uno */
    Itinerary execute(UUID tourId, UUID promoterId);
}
