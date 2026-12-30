package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class InvoiceNotRectifiableException extends BusinessRuleException {
    public InvoiceNotRectifiableException() {
        super("INVOICE_NOT_RECTIFIABLE", "A rectifying invoice cannot be rectified");
    }
}
