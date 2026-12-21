package com.gresk.modules.event.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class EventNotFoundException extends NotFoundException {
    public EventNotFoundException(String eventId) {
        super("EVENT_NOT_FOUND", "Event not found: " + eventId);
    }
}
