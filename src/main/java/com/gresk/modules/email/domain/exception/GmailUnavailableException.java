package com.gresk.modules.email.domain.exception;

import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;

/** Gmail no contesta o ha dado un error. El mensaje nunca lleva lo que respondió. */
public class GmailUnavailableException extends DomainException {

    public GmailUnavailableException(String reason) {
        super(ErrorCategory.EXTERNAL_SERVICE, "GMAIL_UNAVAILABLE", "Ha fallado Gmail: " + reason);
    }
}
