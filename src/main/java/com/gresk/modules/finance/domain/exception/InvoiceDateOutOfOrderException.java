package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Los números de una serie van en orden de fecha. */
public class InvoiceDateOutOfOrderException extends BusinessRuleException {

    private static final DateTimeFormatter SPANISH_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public InvoiceDateOutOfOrderException(LocalDate lastIssueDate) {
        super("INVOICE_DATE_OUT_OF_ORDER", "The series already has an invoice dated " + lastIssueDate, SPANISH_DATE.format(lastIssueDate));
    }
}
