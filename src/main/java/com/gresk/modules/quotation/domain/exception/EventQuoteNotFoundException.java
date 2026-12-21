package com.gresk.modules.quotation.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class EventQuoteNotFoundException extends NotFoundException {
    public EventQuoteNotFoundException(String eventId) {
        super("QUOTE_NOT_FOUND", "No quote found for event: " + eventId);
    }
}
