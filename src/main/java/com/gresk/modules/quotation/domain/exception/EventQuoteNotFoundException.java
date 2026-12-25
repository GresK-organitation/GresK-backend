package com.gresk.modules.quotation.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

/** El concierto no tiene cotización, no existe o es de otra promotora. */
public class EventQuoteNotFoundException extends NotFoundException {
    public EventQuoteNotFoundException(UUID eventId) {
        super("QUOTE_NOT_FOUND", "No quote found for event: " + eventId);
    }
}
