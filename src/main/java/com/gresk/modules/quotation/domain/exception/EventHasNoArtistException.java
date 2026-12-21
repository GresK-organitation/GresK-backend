package com.gresk.modules.quotation.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class EventHasNoArtistException extends BusinessRuleException {
    public EventHasNoArtistException(String eventId) {
        super("EVENT_HAS_NO_ARTIST", "Event has no artist assigned, cannot generate a quote: " + eventId);
    }
}
