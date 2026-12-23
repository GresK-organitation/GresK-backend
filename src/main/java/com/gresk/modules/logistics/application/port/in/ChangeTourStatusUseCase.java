package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.TourStatus;

import java.util.UUID;

public interface ChangeTourStatusUseCase {

    /**
     * @param reason por qué se cancela; {@code null} si no se dice
     * @throws InvalidTourException si desde su estado no se puede pasar a ese
     */
    Tour execute(UUID tourId, UUID promoterId, TourStatus target, String reason);
}
