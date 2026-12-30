package com.gresk.modules.quotation.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

public class QuoteLineNotFoundException extends NotFoundException {
    public QuoteLineNotFoundException(UUID lineId) {
        super("QUOTE_LINE_NOT_FOUND", "Quote line not found: " + lineId);
    }
}
