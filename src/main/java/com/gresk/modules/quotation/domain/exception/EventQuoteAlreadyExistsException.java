package com.gresk.modules.quotation.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class EventQuoteAlreadyExistsException extends ConflictException {
    public EventQuoteAlreadyExistsException(String eventId) {
        super("QUOTE_ALREADY_EXISTS", "A quote already exists for event: " + eventId);
    }
}
