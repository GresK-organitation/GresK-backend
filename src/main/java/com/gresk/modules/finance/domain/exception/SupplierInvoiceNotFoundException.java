package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class SupplierInvoiceNotFoundException extends NotFoundException {
    public SupplierInvoiceNotFoundException(String id) {
        super("SUPPLIER_INVOICE_NOT_FOUND", "Supplier invoice not found: " + id);
    }
}
