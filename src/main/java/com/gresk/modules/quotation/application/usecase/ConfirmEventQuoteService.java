package com.gresk.modules.quotation.application.usecase;

import com.gresk.modules.quotation.application.port.in.ConfirmEventQuoteUseCase;
import com.gresk.modules.quotation.domain.model.EventQuote;
import com.gresk.modules.quotation.domain.port.out.EventQuoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ConfirmEventQuoteService implements ConfirmEventQuoteUseCase {

    private final QuoteLookup lookup;
    private final EventQuoteRepository quotes;

    @Override
    public EventQuote execute(UUID eventId, UUID promoterId) {
        EventQuote quote = lookup.get(eventId, promoterId);
        quote.confirm();
        return quotes.save(quote);
    }
}
