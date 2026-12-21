package com.gresk.modules.email.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;
import java.util.UUID;

/** El evento no existe o no pertenece al promotor autenticado. */
public class EventNotOwnedException extends NotFoundException {
    public EventNotOwnedException(UUID eventId) {
        super("EVENT_NOT_FOUND", "Event not found or not owned by promoter: " + eventId);
    }
}
