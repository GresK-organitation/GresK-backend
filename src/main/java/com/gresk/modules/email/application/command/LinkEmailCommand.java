package com.gresk.modules.email.application.command;

import com.gresk.modules.email.domain.exception.InvalidLinkRequestException;

import java.util.UUID;

/** Exactamente uno de los tres: evento, producción o general. */
public record LinkEmailCommand(UUID emailId, UUID promoterId, UUID eventId, UUID showId, boolean general) {

    public LinkEmailCommand {
        int options = (eventId != null ? 1 : 0) + (showId != null ? 1 : 0) + (general ? 1 : 0);
        if (options != 1) throw new InvalidLinkRequestException();
    }
}
