package com.gresk.modules.email.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** La petición de vínculo debe indicar exactamente una opción: evento, producción o "general". */
public class InvalidLinkRequestException extends BusinessRuleException {
    public InvalidLinkRequestException() {
        super("INVALID_LINK_REQUEST", "Indica exactamente una opción: eventId, showId o general=true");
    }
}
