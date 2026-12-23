package com.gresk.modules.quotation.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.quotation.application.port.in.GenerateEventQuoteUseCase;
import com.gresk.modules.quotation.domain.exception.EventHasNoArtistException;
import com.gresk.modules.quotation.domain.exception.EventQuoteAlreadyExistsException;
import com.gresk.modules.quotation.domain.model.EventQuote;
import com.gresk.modules.quotation.domain.model.QuoteLine;
import com.gresk.modules.quotation.domain.model.valueobject.SupplierAssignment;
import com.gresk.modules.quotation.domain.port.out.EventQuoteRepository;
import com.gresk.modules.rider.api.RiderApi;
import com.gresk.modules.rider.api.RiderItemCategory;
import com.gresk.modules.rider.api.RiderView;
import com.gresk.modules.supplier.api.SupplierApi;
import com.gresk.modules.supplier.api.SupplierCategory;
import com.gresk.modules.supplier.api.SupplierOfferView;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.SupplierId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class GenerateEventQuoteService implements GenerateEventQuoteUseCase {

    private final EventQuoteRepository quotes;
    private final EventApi events;
    private final RiderApi riders;
    private final SupplierApi suppliers;

    @Override
    public EventQuote execute(UUID eventId, UUID promoterId, String currency) {
        EventView event = events.getOwned(eventId, promoterId);
        if (event.artistIds().isEmpty()) throw new EventHasNoArtistException(eventId);
        EventId quoted = new EventId(eventId);
        PromoterId owner = PromoterId.of(promoterId);
        if (quotes.findByEvent(quoted, owner).isPresent()) throw new EventQuoteAlreadyExistsException(eventId);

        List<QuoteLine> lines = riders.findLatestPublished(event.artistIds().getFirst(), promoterId)
                .map(rider -> lines(rider, suppliers.findCheapestOffers(promoterId, currency))).orElse(List.of());
        return quotes.save(EventQuote.create(quoted, owner, currency, lines));
    }

    private static List<QuoteLine> lines(RiderView rider, Map<SupplierCategory, SupplierOfferView> offers) {
        return rider.items().stream().map(item -> QuoteLine.from(rider.id(), item, assignment(offers.get(supplierFor(item.category()))))).toList();
    }

    static SupplierAssignment assignment(SupplierOfferView offer) {
        return offer == null ? null : new SupplierAssignment(SupplierId.of(offer.supplierId()), offer.catalogItemId(), offer.unitPrice());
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
