package com.gresk.modules.tastemaker.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class InvalidTastemakerException extends BusinessRuleException {
    public InvalidTastemakerException(String message) {
        super("INVALID_TASTEMAKER", message);
    }
}
