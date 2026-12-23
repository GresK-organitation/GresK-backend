package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

public class InvalidInvoiceException extends ValidationException {
    public InvalidInvoiceException(String message) {
        super("INVALID_INVOICE", message);
    }
}
