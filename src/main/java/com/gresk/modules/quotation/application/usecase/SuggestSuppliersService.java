package com.gresk.modules.quotation.application.usecase;

import com.gresk.modules.quotation.application.dto.SupplierSuggestion;
import com.gresk.modules.quotation.application.port.in.SuggestSuppliersUseCase;
import com.gresk.modules.quotation.domain.model.EventQuote;
import com.gresk.modules.quotation.domain.model.QuoteLine;
import com.gresk.modules.rider.api.RiderItemCategory;
import com.gresk.modules.supplier.api.SupplierApi;
import com.gresk.modules.supplier.api.SupplierCategory;
import com.gresk.modules.supplier.api.SupplierOfferView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SuggestSuppliersService implements SuggestSuppliersUseCase {

    private final QuoteLookup lookup;
    private final SupplierApi suppliers;

    @Override
    public List<SupplierSuggestion> execute(UUID eventId, UUID promoterId) {
        EventQuote quote = lookup.get(eventId, promoterId);
        List<QuoteLine> pending = quote.pendingLines();
        if (pending.isEmpty()) return List.of();
        Map<SupplierCategory, SupplierOfferView> cheapest = suppliers.findCheapestOffers(promoterId, quote.getCurrency());
        return pending.stream().filter(line -> cheapest.containsKey(supplierFor(line.category())))
                .map(line -> new SupplierSuggestion(line.id(), cheapest.get(supplierFor(line.category())))).toList();
    }

    private static SupplierCategory supplierFor(RiderItemCategory category) {
        return switch (category) {
            case SOUND_PA, MICROPHONE -> SupplierCategory.SOUND;
            case BACKLINE -> SupplierCategory.BACKLINE_RENTAL;
            case LIGHTING -> SupplierCategory.LIGHTING;
            case STAGE -> SupplierCategory.STAGING;
            case CATERING, DIET -> SupplierCategory.CATERING;
            case ACCOMMODATION -> SupplierCategory.ACCOMMODATION;
            case TRANSPORT -> SupplierCategory.TRANSPORT;
            case DRESSING_ROOM, OTHER -> SupplierCategory.OTHER;
        };
    }
}
