package com.gresk.modules.rider.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

/** El rider no existe, es de otra promotora o el enlace con el que se pide ya no vale. */
public class RiderNotFoundException extends NotFoundException {

    public RiderNotFoundException(UUID riderId) {
        super("RIDER_NOT_FOUND", "Rider not found: " + riderId);
    }
}
