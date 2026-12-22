package com.gresk.modules.quotation.application.usecase;

import com.gresk.modules.quotation.domain.exception.EventQuoteNotFoundException;
import com.gresk.modules.quotation.domain.model.EventQuote;
import com.gresk.modules.quotation.domain.model.QuoteId;
import com.gresk.modules.quotation.domain.port.out.EventQuoteRepositoryPort;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConfirmEventQuoteUseCase {

    private final EventQuoteRepositoryPort eventQuoteRepository;

    @Transactional
    public EventQuote execute(String quoteId, String promoterId) {
        EventQuote quote = eventQuoteRepository.findById(QuoteId.of(quoteId))
                .filter(found -> found.getPromoterId().equals(PromoterId.of(promoterId)))
                .orElseThrow(() -> new EventQuoteNotFoundException(quoteId));

        quote.confirm();
        return eventQuoteRepository.save(quote);
    }
}
