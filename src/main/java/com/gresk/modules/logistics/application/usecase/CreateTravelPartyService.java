package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.CreateTravelPartyUseCase;
import com.gresk.modules.logistics.domain.exception.TravelPartyAlreadyExistsException;
import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.TravelParty;
import com.gresk.modules.logistics.domain.port.out.TravelPartyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateTravelPartyService implements CreateTravelPartyUseCase {

    private final LogisticsLookups lookups;
    private final TravelPartyRepository travelParties;

    @Override
    public TravelParty execute(UUID tourId, UUID promoterId) {
        Tour tour = lookups.tour(tourId, promoterId);
        if (travelParties.findByTour(tour.getId(), tour.getPromoterId()).isPresent()) throw new TravelPartyAlreadyExistsException(tourId);
        return travelParties.save(TravelParty.create(tour));
    }
}
