package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.GetTravelPartyByTourUseCase;
import com.gresk.modules.logistics.domain.model.TravelParty;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetTravelPartyByTourService implements GetTravelPartyByTourUseCase {

    private final LogisticsLookups lookups;

    @Override
    public TravelParty execute(UUID tourId, UUID promoterId) {
        return lookups.travelPartyOf(tourId, promoterId);
    }
}
