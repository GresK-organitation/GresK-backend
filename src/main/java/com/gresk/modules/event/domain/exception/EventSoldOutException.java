package com.gresk.modules.event.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class EventSoldOutException extends ConflictException {
    public EventSoldOutException() {
        super("TICKETS_SOLD_OUT", "Las entradas están agotadas.");
    }
}
