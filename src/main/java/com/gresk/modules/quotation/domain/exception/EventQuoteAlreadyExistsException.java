package com.gresk.modules.quotation.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

import java.util.UUID;

public class EventQuoteAlreadyExistsException extends ConflictException {
    public EventQuoteAlreadyExistsException(UUID eventId) {
        super("QUOTE_ALREADY_EXISTS", "A quote already exists for event: " + eventId);
    }
}
