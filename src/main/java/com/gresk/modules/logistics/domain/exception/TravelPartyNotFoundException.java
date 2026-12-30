package com.gresk.modules.logistics.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

/** El grupo de viaje no existe, es de otra promotora o la gira aún no lo tiene. */
public class TravelPartyNotFoundException extends NotFoundException {

    /** @param id del grupo o de su gira */
    public TravelPartyNotFoundException(UUID id) {
        super("TRAVEL_PARTY_NOT_FOUND", "Travel party not found: " + id);
    }
}
