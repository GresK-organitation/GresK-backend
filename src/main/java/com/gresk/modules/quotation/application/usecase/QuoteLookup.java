package com.gresk.modules.quotation.application.usecase;

import com.gresk.modules.quotation.domain.exception.EventQuoteNotFoundException;
import com.gresk.modules.quotation.domain.model.EventQuote;
import com.gresk.modules.quotation.domain.port.out.EventQuoteRepository;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Busca la cotización de un concierto de una promotora. La de otra, como si no existiera. */
@Component
@RequiredArgsConstructor
class QuoteLookup {

    private final EventQuoteRepository quotes;

    EventQuote get(UUID eventId, UUID promoterId) {
        return quotes.findByEvent(new EventId(eventId), PromoterId.of(promoterId)).orElseThrow(() -> new EventQuoteNotFoundException(eventId));
    }
}
