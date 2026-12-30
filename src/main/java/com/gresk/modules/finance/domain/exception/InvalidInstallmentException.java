package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

public class InvalidInstallmentException extends ValidationException {
    public InvalidInstallmentException(String message) {
        super("INVALID_INSTALLMENT", message);
    }
}
