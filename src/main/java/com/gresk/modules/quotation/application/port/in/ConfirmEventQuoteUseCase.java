package com.gresk.modules.quotation.application.port.in;

import com.gresk.modules.quotation.domain.model.EventQuote;

import java.util.UUID;

/** Cierra la cotización: a partir de ahí no se cambia. */
public interface ConfirmEventQuoteUseCase {

    /** @throws com.gresk.modules.quotation.domain.exception.QuoteAlreadyConfirmedException si ya lo estaba */
    EventQuote execute(UUID eventId, UUID promoterId);
}
