package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

/** La promotora no ha configurado el acceso anticipado de ese evento. */
public class EarlyAccessNotConfiguredException extends NotFoundException {

    public EarlyAccessNotConfiguredException() {
        super("EARLY_ACCESS_NOT_CONFIGURED", "Este evento no tiene acceso anticipado.");
    }
}
