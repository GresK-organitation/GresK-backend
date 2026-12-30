package com.gresk.modules.event.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

/** Es demasiado pronto, demasiado tarde o el concierto está cancelado: en la puerta no se valida ninguna entrada. */
public class EventDoorsClosedException extends ConflictException {
    public EventDoorsClosedException(String message) {
        super("EVENT_DOORS_CLOSED", message);
    }
}
