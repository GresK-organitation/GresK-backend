package com.gresk.modules.email.domain.exception;

/** La petición de vínculo debe indicar exactamente una opción: evento, producción o "general". */
public class InvalidLinkRequestException extends RuntimeException {
    public InvalidLinkRequestException() {
        super("Indica exactamente una opción: eventId, showId o general=true");
    }
}
