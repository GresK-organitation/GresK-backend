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
import com.gresk.modules.supplier.api.SupplierApi;
import com.gresk.modules.supplier.api.SupplierCategory;
import com.gresk.modules.supplier.api.SupplierOfferView;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.SupplierId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GenerateEventQuoteUseCase {

    private final EventQuoteRepositoryPort eventQuoteRepository;
    private final EventApi events;
    private final RiderApi riders;
    private final SupplierApi suppliers;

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

        Map<SupplierCategory, SupplierOfferView> offers = suppliers.findCheapestOffers(promoterId.value(), command.currency());
        riders.findLatestPublished(event.artistIds().getFirst(), promoterId.value())
                .ifPresent(rider -> rider.items().forEach(item -> quote.addLine(buildQuoteLine(rider.id(), item, offers))));

        return eventQuoteRepository.save(quote);
    }

    private QuoteLine buildQuoteLine(UUID riderId, RiderView.Item item, Map<SupplierCategory, SupplierOfferView> offers) {
        RiderType type = item.category().isHospitality() ? RiderType.HOSPITALITY : RiderType.TECHNICAL;
        QuoteLine line = QuoteLine.fromRiderItem(new RiderItemReference(type, riderId, item.id()), item.category(), item.description(),
                item.quantity(), item.fulfillmentSource());

        SupplierOfferView offer = offers.get(toSupplierCategory(item.category()));
        if (offer != null) line.assignSupplier(SupplierId.of(offer.supplierId()), offer.catalogItemId(), offer.unitPrice());
        return line;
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
}
