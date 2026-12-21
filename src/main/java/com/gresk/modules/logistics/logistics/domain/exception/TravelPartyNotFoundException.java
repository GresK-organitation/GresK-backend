package com.gresk.modules.logistics.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class TravelPartyNotFoundException extends NotFoundException {
    public TravelPartyNotFoundException(String travelPartyId) {
        super("TRAVEL_PARTY_NOT_FOUND", "Travel party not found: " + travelPartyId);
    }
}
