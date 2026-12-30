package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

/** La misma factura del mismo proveedor ya está registrada en algún concierto. Se puede confirmar que es otra. */
public class DuplicateSupplierInvoiceException extends ConflictException {

    public DuplicateSupplierInvoiceException(String invoiceNumber, String supplier) {
        super("DUPLICATE_SUPPLIER_INVOICE", "Ya tienes registrada la factura " + invoiceNumber + " de " + supplier + ". Si es otra distinta, confírmalo.");
    }
}
