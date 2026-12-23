package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

public class InvalidWithholdingException extends ValidationException {
    public InvalidWithholdingException(String message) {
        super("INVALID_WITHHOLDING", message);
    }
}
