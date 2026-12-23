package com.gresk.modules.rider.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

public class RiderAlertNotFoundException extends NotFoundException {

    public RiderAlertNotFoundException(UUID alertId) {
        super("RIDER_ALERT_NOT_FOUND", "Rider alert not found: " + alertId);
    }
}
