package com.gresk.modules.quotation.application.usecase;

import com.gresk.modules.quotation.application.port.in.AssignSupplierUseCase;
import com.gresk.modules.quotation.domain.model.EventQuote;
import com.gresk.modules.quotation.domain.port.out.EventQuoteRepository;
import com.gresk.modules.supplier.api.SupplierApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AssignSupplierService implements AssignSupplierUseCase {

    private final QuoteLookup lookup;
    private final EventQuoteRepository quotes;
    private final SupplierApi suppliers;

    @Override
    public EventQuote execute(UUID eventId, UUID promoterId, UUID lineId, UUID supplierId, UUID catalogItemId) {
        EventQuote quote = lookup.get(eventId, promoterId);
        quote.assignSupplier(lineId, GenerateEventQuoteService.assignment(suppliers.getOffer(supplierId, catalogItemId, promoterId)));
        return quotes.save(quote);
    }
}
