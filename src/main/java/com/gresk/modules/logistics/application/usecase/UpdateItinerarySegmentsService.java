package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.UpdateItinerarySegmentsUseCase;
import com.gresk.modules.logistics.domain.model.Itinerary;
import com.gresk.modules.logistics.domain.model.valueobject.ItinerarySegment;
import com.gresk.modules.logistics.domain.port.out.ItineraryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateItinerarySegmentsService implements UpdateItinerarySegmentsUseCase {

    private final LogisticsLookups lookups;
    private final ItineraryRepository itineraries;

    @Override
    public Itinerary execute(UUID itineraryId, UUID promoterId, List<ItinerarySegment> segments) {
        Itinerary itinerary = lookups.itinerary(itineraryId, promoterId);
        itinerary.replaceSegments(segments);
        return itineraries.save(itinerary);
    }
}
