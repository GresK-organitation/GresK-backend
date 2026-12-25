package com.gresk.modules.quotation.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.quotation.application.port.in.GenerateEventQuoteUseCase;
import com.gresk.modules.quotation.domain.exception.EventHasNoArtistException;
import com.gresk.modules.quotation.domain.exception.EventQuoteAlreadyExistsException;
import com.gresk.modules.quotation.domain.model.EventQuote;
import com.gresk.modules.quotation.domain.model.QuoteLine;
import com.gresk.modules.quotation.domain.port.out.EventQuoteRepository;
import com.gresk.modules.rider.api.RiderApi;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class GenerateEventQuoteService implements GenerateEventQuoteUseCase {

    private final EventQuoteRepository quotes;
    private final EventApi events;
    private final RiderApi riders;

    @Override
    public EventQuote execute(UUID eventId, UUID promoterId, String currency) {
        EventView event = events.getOwned(eventId, promoterId);
        if (event.artistIds().isEmpty()) throw new EventHasNoArtistException(eventId);
        EventId quoted = new EventId(eventId);
        PromoterId owner = PromoterId.of(promoterId);
        if (quotes.findByEvent(quoted, owner).isPresent()) throw new EventQuoteAlreadyExistsException(eventId);

        List<QuoteLine> lines = riders.findLatestPublished(event.artistIds().getFirst(), promoterId)
                .map(rider -> rider.items().stream().map(item -> QuoteLine.from(rider.id(), item)).toList()).orElse(List.of());
        return quotes.save(EventQuote.create(quoted, owner, currency, lines));
    }
}
