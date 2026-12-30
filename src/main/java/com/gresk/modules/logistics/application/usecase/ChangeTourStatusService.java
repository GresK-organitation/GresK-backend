package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.ChangeTourStatusUseCase;
import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.TourStatus;
import com.gresk.modules.logistics.domain.port.out.TourRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ChangeTourStatusService implements ChangeTourStatusUseCase {

    private final LogisticsLookups lookups;
    private final TourRepository tours;

    @Override
    public Tour execute(UUID tourId, UUID promoterId, TourStatus target, String reason) {
        Tour tour = lookups.tour(tourId, promoterId);
        tour.changeStatus(target, reason);
        return tours.save(tour);
    }
}
