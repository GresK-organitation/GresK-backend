package com.gresk.modules.email.domain.exception;

import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;

/** Ninguna capa del pipeline pudo clasificar el correo (incluida la capa Claude). */
public class EmailClassificationException extends DomainException {
    public EmailClassificationException(String message, Throwable cause) {
        super(ErrorCategory.EXTERNAL_SERVICE, "EMAIL_CLASSIFICATION_FAILED", message, cause);
    }
}
