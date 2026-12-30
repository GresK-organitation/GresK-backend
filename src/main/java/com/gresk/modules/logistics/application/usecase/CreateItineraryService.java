package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.CreateItineraryUseCase;
import com.gresk.modules.logistics.domain.exception.ItineraryAlreadyExistsException;
import com.gresk.modules.logistics.domain.model.Itinerary;
import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.port.out.ItineraryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateItineraryService implements CreateItineraryUseCase {

    private final LogisticsLookups lookups;
    private final ItineraryRepository itineraries;

    @Override
    public Itinerary execute(UUID tourId, UUID promoterId) {
        Tour tour = lookups.tour(tourId, promoterId);
        if (itineraries.findByTour(tour.getId(), tour.getPromoterId()).isPresent()) throw new ItineraryAlreadyExistsException(tourId);
        return itineraries.save(Itinerary.create(tour));
    }
}
