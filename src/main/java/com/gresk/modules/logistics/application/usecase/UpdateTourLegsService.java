package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.UpdateTourLegsUseCase;
import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.valueobject.TourLeg;
import com.gresk.modules.logistics.domain.port.out.TourRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateTourLegsService implements UpdateTourLegsUseCase {

    private final LogisticsLookups lookups;
    private final TourRepository tours;

    @Override
    public Tour execute(UUID tourId, UUID promoterId, List<TourLeg> legs) {
        Tour tour = lookups.tour(tourId, promoterId);
        tour.replaceLegs(legs);
        return tours.save(tour);
    }
}
