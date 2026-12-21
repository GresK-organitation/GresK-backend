package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class EventNotFoundForStampException extends NotFoundException {
    public EventNotFoundForStampException(String message) { super("EVENT_NOT_FOUND", message); }
}
