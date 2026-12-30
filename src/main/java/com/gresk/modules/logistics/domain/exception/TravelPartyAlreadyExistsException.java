package com.gresk.modules.logistics.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

import java.util.UUID;

/** Una gira solo tiene un grupo de viaje. */
public class TravelPartyAlreadyExistsException extends ConflictException {

    public TravelPartyAlreadyExistsException(UUID tourId) {
        super("TRAVEL_PARTY_ALREADY_EXISTS", "A travel party already exists for tour: " + tourId);
    }
}
