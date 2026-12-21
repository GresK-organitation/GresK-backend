package com.gresk.modules.event.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class EventAlreadyStartedException extends ConflictException {
    public EventAlreadyStartedException() {
        super("EVENT_ALREADY_STARTED", "Este concierto ya ha empezado: la venta está cerrada.");
    }
}
