package com.gresk.modules.quotation.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** Un precio en una moneda distinta de la de la cotización: sumarlos no tendría sentido. */
public class QuoteCurrencyMismatchException extends BusinessRuleException {
    public QuoteCurrencyMismatchException(String quoteCurrency, String priceCurrency) {
        super("QUOTE_CURRENCY_MISMATCH", "Quote is in " + quoteCurrency + " but the price is in " + priceCurrency, quoteCurrency, priceCurrency);
    }
}
