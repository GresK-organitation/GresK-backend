package com.gresk.modules.ticket.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

/** El concierto está en venta anticipada y esta persona no la ha canjeado. */
public class EarlyAccessRequiredException extends ForbiddenException {
    public EarlyAccessRequiredException() {
        super("EARLY_ACCESS_REQUIRED", "Este concierto está en venta anticipada: canjea antes tu acceso con el pasaporte.");
    }
}
