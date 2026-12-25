package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.Itinerary;

import java.util.UUID;

public interface GetItineraryByTourUseCase {

    Itinerary execute(UUID tourId, UUID promoterId);
}
