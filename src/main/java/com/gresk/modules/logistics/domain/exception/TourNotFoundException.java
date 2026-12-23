package com.gresk.modules.logistics.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

/** La gira no existe o es de otra promotora. */
public class TourNotFoundException extends NotFoundException {

    public TourNotFoundException(UUID tourId) {
        super("TOUR_NOT_FOUND", "Tour not found: " + tourId);
    }
}
