package com.gresk.modules.quotation.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class QuoteAlreadyConfirmedException extends ConflictException {
    public QuoteAlreadyConfirmedException() {
        super("QUOTE_ALREADY_CONFIRMED", "Cannot modify a confirmed quote");
    }
}
