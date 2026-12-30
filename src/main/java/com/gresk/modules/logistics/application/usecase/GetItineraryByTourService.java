package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.GetItineraryByTourUseCase;
import com.gresk.modules.logistics.domain.model.Itinerary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetItineraryByTourService implements GetItineraryByTourUseCase {

    private final LogisticsLookups lookups;

    @Override
    public Itinerary execute(UUID tourId, UUID promoterId) {
        return lookups.itineraryOf(tourId, promoterId);
    }
}
