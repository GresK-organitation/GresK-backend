package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** Sin nombre, NIF y domicilio de quien la emite, una factura no es válida. */
public class InvoiceIssuerIncompleteException extends BusinessRuleException {
    public InvoiceIssuerIncompleteException() {
        super("INVOICE_ISSUER_INCOMPLETE", "The promoter has no complete company profile");
    }
}
