package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

/** El evento es de otra promotora. */
public class EarlyAccessNotOwnedException extends ForbiddenException {

    public EarlyAccessNotOwnedException() {
        super("EVENT_FORBIDDEN", "Este evento no es tuyo.");
    }
}
