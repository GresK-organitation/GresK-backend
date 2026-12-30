package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.GetTourUseCase;
import com.gresk.modules.logistics.domain.model.Tour;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetTourService implements GetTourUseCase {

    private final LogisticsLookups lookups;

    @Override
    public Tour execute(UUID tourId, UUID promoterId) {
        return lookups.tour(tourId, promoterId);
    }
}
