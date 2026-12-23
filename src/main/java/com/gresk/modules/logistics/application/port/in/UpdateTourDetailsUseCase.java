package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.valueobject.TourDetails;

import java.util.UUID;

public interface UpdateTourDetailsUseCase {

    /** @throws InvalidTourException si la gira ya está terminada o cancelada */
    Tour execute(UUID tourId, UUID promoterId, TourDetails details);
}
