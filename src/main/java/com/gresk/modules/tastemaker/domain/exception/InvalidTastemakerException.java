package com.gresk.modules.tastemaker.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** Los datos o el estado del perfil no lo permiten. */
public class InvalidTastemakerException extends BusinessRuleException {

    public InvalidTastemakerException(String message) {
        super("INVALID_TASTEMAKER", message);
    }
}
