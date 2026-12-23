package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.UpdateTourDetailsUseCase;
import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.valueobject.TourDetails;
import com.gresk.modules.logistics.domain.port.out.TourRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateTourDetailsService implements UpdateTourDetailsUseCase {

    private final LogisticsLookups lookups;
    private final TourRepository tours;

    @Override
    public Tour execute(UUID tourId, UUID promoterId, TourDetails details) {
        Tour tour = lookups.tour(tourId, promoterId);
        tour.updateDetails(details);
        return tours.save(tour);
    }
}
