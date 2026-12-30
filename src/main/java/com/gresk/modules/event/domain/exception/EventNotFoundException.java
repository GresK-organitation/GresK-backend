package com.gresk.modules.event.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

/** El evento no existe o no es de quien pregunta: por fuera no se distingue. */
public class EventNotFoundException extends NotFoundException {

    public EventNotFoundException(UUID eventId) {
        super("EVENT_NOT_FOUND", "Event not found: " + eventId);
    }
}
