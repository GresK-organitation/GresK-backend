package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class EventNotFoundException extends NotFoundException {
    public EventNotFoundException(String id) {
        super("EVENT_NOT_FOUND", "Event not found: " + id);
    }
}
