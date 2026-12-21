package com.gresk.modules.email.domain.exception;

import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;

/** Gmail rechazó o no pudo enviar el mensaje. */
public class EmailSendFailedException extends DomainException {
    public EmailSendFailedException(String message, Throwable cause) {
        super(ErrorCategory.EXTERNAL_SERVICE, "EMAIL_SEND_FAILED", message, cause);
    }
}
