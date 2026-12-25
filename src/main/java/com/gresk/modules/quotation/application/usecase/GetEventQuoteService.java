package com.gresk.modules.quotation.application.usecase;

import com.gresk.modules.quotation.application.port.in.GetEventQuoteUseCase;
import com.gresk.modules.quotation.domain.model.EventQuote;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetEventQuoteService implements GetEventQuoteUseCase {

    private final QuoteLookup lookup;

    @Override
    public EventQuote execute(UUID eventId, UUID promoterId) {
        return lookup.get(eventId, promoterId);
    }
}
