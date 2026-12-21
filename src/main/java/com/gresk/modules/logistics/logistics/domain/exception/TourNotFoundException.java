package com.gresk.modules.logistics.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class TourNotFoundException extends NotFoundException {
    public TourNotFoundException(String tourId) {
        super("TOUR_NOT_FOUND", "Tour not found: " + tourId);
    }
}
