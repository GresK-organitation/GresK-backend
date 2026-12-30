package com.gresk.modules.logistics.domain.port.out;

import com.gresk.modules.logistics.domain.model.Itinerary;
import com.gresk.modules.logistics.domain.model.ItineraryId;
import com.gresk.modules.logistics.domain.model.TourId;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Optional;

public interface ItineraryRepository {

    /** @throws ItineraryAlreadyExistsException si es nuevo y la gira ya tiene otro */
    Itinerary save(Itinerary itinerary);

    Optional<Itinerary> findById(ItineraryId id, PromoterId promoterId);

    Optional<Itinerary> findByTour(TourId tourId, PromoterId promoterId);
}
