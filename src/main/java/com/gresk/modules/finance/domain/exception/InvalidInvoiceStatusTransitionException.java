package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class InvalidInvoiceStatusTransitionException extends BusinessRuleException {
    public InvalidInvoiceStatusTransitionException(String message) {
        super("INVALID_INVOICE_STATUS_TRANSITION", message);
    }
}
