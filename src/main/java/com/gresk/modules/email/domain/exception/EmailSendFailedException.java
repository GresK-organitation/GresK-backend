package com.gresk.modules.email.domain.exception;

import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;

/** Gmail no ha enviado el mensaje. El mensaje nunca lleva lo que respondió. */
public class EmailSendFailedException extends DomainException {

    public EmailSendFailedException(String reason) {
        super(ErrorCategory.EXTERNAL_SERVICE, "EMAIL_SEND_FAILED", "Gmail no ha enviado el mensaje: " + reason);
    }
}
