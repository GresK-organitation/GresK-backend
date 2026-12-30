package com.gresk.modules.quotation.application.port.in;

import com.gresk.modules.quotation.domain.model.EventQuote;

import java.util.UUID;

/** La cotización de un concierto. */
public interface GetEventQuoteUseCase {

    /** @throws com.gresk.modules.quotation.domain.exception.EventQuoteNotFoundException si no tiene o es de otra promotora */
    EventQuote execute(UUID eventId, UUID promoterId);
}
