package com.gresk.modules.logistics.domain.port.out;

import com.gresk.modules.logistics.domain.model.TourId;
import com.gresk.modules.logistics.domain.model.TravelParty;
import com.gresk.modules.logistics.domain.model.TravelPartyId;
import com.gresk.shared.domain.id.PromoterId;

import java.time.LocalDate;
import java.util.Optional;

public interface TravelPartyRepository {

    /** @throws TravelPartyAlreadyExistsException si es nuevo y la gira ya tiene otro */
    TravelParty save(TravelParty travelParty);

    Optional<TravelParty> findById(TravelPartyId id, PromoterId promoterId);

    Optional<TravelParty> findByTour(TourId tourId, PromoterId promoterId);

    /** Borra las necesidades de quienes viajaron en giras acabadas ese día o antes. @return cuántas */
    int deleteNeedsOfToursEndedBy(LocalDate date);
}
