package com.gresk.modules.quotation.domain.port.out;

import com.gresk.modules.quotation.domain.model.EventQuote;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Optional;

/** Las cotizaciones, una por concierto. */
public interface EventQuoteRepository {

    /** @throws com.gresk.modules.quotation.domain.exception.EventQuoteAlreadyExistsException si el concierto ya tiene otra */
    EventQuote save(EventQuote quote);

    /** Vacío también si es de otra promotora. */
    Optional<EventQuote> findByEvent(EventId eventId, PromoterId promoterId);
}
