package com.gresk.modules.quotation.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

import java.util.UUID;

/** Sin artista no hay rider del que sacar la cotización. */
public class EventHasNoArtistException extends BusinessRuleException {
    public EventHasNoArtistException(UUID eventId) {
        super("EVENT_HAS_NO_ARTIST", "Event has no artist assigned, cannot generate a quote: " + eventId);
    }
}
