package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** Un importe en una moneda distinta de la del concierto o el contrato: sumarlos no tendría sentido. */
public class FinanceCurrencyMismatchException extends BusinessRuleException {
    public FinanceCurrencyMismatchException(String expected, String received) {
        super("FINANCE_CURRENCY_MISMATCH", "Expected an amount in " + expected + " but got " + received, expected, received);
    }
}
