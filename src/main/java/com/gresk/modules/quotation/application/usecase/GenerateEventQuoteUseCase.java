package com.gresk.modules.quotation.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.quotation.application.command.GenerateEventQuoteCommand;
import com.gresk.modules.quotation.domain.exception.EventHasNoArtistException;
import com.gresk.modules.quotation.domain.exception.EventQuoteAlreadyExistsException;
import com.gresk.modules.quotation.domain.model.EventQuote;
import com.gresk.modules.quotation.domain.model.QuoteLine;
import com.gresk.modules.quotation.domain.model.valueobject.RiderItemReference;
import com.gresk.modules.quotation.domain.model.valueobject.RiderType;
import com.gresk.modules.quotation.domain.port.out.EventQuoteRepositoryPort;
import com.gresk.modules.rider.api.RiderApi;
import com.gresk.modules.rider.api.RiderItemCategory;
import com.gresk.modules.rider.api.RiderView;
import com.gresk.modules.supplier.domain.model.CatalogItem;
import com.gresk.modules.supplier.domain.model.Supplier;
import com.gresk.modules.supplier.domain.model.valueobject.SupplierCategory;
import com.gresk.modules.supplier.domain.port.out.SupplierRepositoryPort;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GenerateEventQuoteUseCase {

    private final EventQuoteRepositoryPort eventQuoteRepository;
    private final EventApi events;
    private final RiderApi riders;
    private final SupplierRepositoryPort supplierRepository;

    @Transactional
    public EventQuote execute(GenerateEventQuoteCommand command) {
        EventId eventId = EventId.of(command.eventId());
        PromoterId promoterId = PromoterId.of(command.promoterId());

        EventView event = events.getOwned(eventId.value(), promoterId.value());
        if (event.artistIds().isEmpty()) {
            throw new EventHasNoArtistException(command.eventId());
        }
        if (eventQuoteRepository.findByEventId(eventId.value()).isPresent()) {
            throw new EventQuoteAlreadyExistsException(command.eventId());
        }

        // Cotización sobre el cabeza de cartel -- mismo comportamiento que cuando el evento
        // solo admitía un artista; desglosar cotización por artista queda fuera de este cambio.
        EventQuote quote = EventQuote.open(eventId.value(), promoterId, command.currency());

        riders.findLatestPublished(event.artistIds().getFirst(), promoterId.value())
                .ifPresent(rider -> rider.items().forEach(item -> quote.addLine(buildQuoteLine(rider.id(), item, promoterId))));

        return eventQuoteRepository.save(quote);
    }

    private QuoteLine buildQuoteLine(UUID riderId, RiderView.Item item, PromoterId promoterId) {
        RiderType type = item.category().isHospitality() ? RiderType.HOSPITALITY : RiderType.TECHNICAL;
        QuoteLine line = QuoteLine.fromRiderItem(new RiderItemReference(type, riderId, item.id()), item.category(), item.description(),
                item.quantity(), item.fulfillmentSource());

        findCheapestCatalogMatch(promoterId, item.category())
                .ifPresent(match -> line.assignSupplier(match.supplier().getId(), match.catalogItem().getId(),
                        match.catalogItem().getUnitPrice()));

        return line;
    }

    private Optional<SupplierCatalogMatch> findCheapestCatalogMatch(PromoterId promoterId, RiderItemCategory category) {
        SupplierCategory supplierCategory = toSupplierCategory(category);
        List<Supplier> candidates = supplierRepository.findByPromoterAndCategory(promoterId, supplierCategory, null);

        Optional<SupplierCatalogMatch> best = Optional.empty();
        for (Supplier supplier : candidates) {
            for (CatalogItem catalogItem : supplier.getCatalog()) {
                if (catalogItem.getCategory() != supplierCategory || !catalogItem.isActive()) continue;
                if (best.isEmpty() || isCheaper(catalogItem.getUnitPrice(), best.get().catalogItem().getUnitPrice())) {
                    best = Optional.of(new SupplierCatalogMatch(supplier, catalogItem));
                }
            }
        }
        return best;
    }

    private boolean isCheaper(Money candidate, Money current) {
        return candidate.currency().equals(current.currency()) && candidate.amount().compareTo(current.amount()) < 0;
    }

    private SupplierCategory toSupplierCategory(RiderItemCategory category) {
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

    private record SupplierCatalogMatch(Supplier supplier, CatalogItem catalogItem) {}
}
