package com.gresk.modules.review.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** Solo puede valorar quien entró: su entrada se tiene que haber escaneado en la puerta. */
public class TicketNotScannedException extends BusinessRuleException {
    public TicketNotScannedException() {
        super("REVIEW_TICKET_NOT_SCANNED", "Solo pueden valorar el concierto quienes entraron: tu entrada no se escaneó en la puerta.");
    }
}
