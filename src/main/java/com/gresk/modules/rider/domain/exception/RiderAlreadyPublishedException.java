package com.gresk.modules.rider.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class RiderAlreadyPublishedException extends ConflictException {

    public RiderAlreadyPublishedException() {
        super("RIDER_ALREADY_PUBLISHED", "Rider is already published");
    }
}
