package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class InvalidSupplierInvoiceStatusTransitionException extends BusinessRuleException {
    public InvalidSupplierInvoiceStatusTransitionException(String message) {
        super("INVALID_SUPPLIER_INVOICE_STATUS_TRANSITION", message);
    }
}
