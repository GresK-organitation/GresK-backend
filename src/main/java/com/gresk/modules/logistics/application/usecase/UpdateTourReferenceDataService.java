package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.UpdateTourReferenceDataUseCase;
import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.valueobject.EmergencyContact;
import com.gresk.modules.logistics.domain.model.valueobject.PointOfInterest;
import com.gresk.modules.logistics.domain.port.out.TourRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateTourReferenceDataService implements UpdateTourReferenceDataUseCase {

    private final LogisticsLookups lookups;
    private final TourRepository tours;

    @Override
    public Tour execute(UUID tourId, UUID promoterId, List<EmergencyContact> contacts, List<PointOfInterest> places) {
        Tour tour = lookups.tour(tourId, promoterId);
        tour.replaceReferenceData(contacts, places);
        return tours.save(tour);
    }
}
