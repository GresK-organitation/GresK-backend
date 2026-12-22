package com.gresk.modules.show.infrastructure.event;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventListingApi;
import com.gresk.modules.show.domain.port.out.MarketplaceListingPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Adaptador anti-corrupción hacia el módulo {@code event} (ver Javadoc de
 * {@link MarketplaceListingPort}). El {@code venueId} que llega aquí ya viene resuelto por
 * {@code SetListingDraftService} desde el {@code VenueBooking} del show -- este adaptador solo
 * traduce el request hacia el módulo {@code event}, que resuelve el resto de la ficha del recinto
 * contra el catálogo global.
 */
@Component
@RequiredArgsConstructor
public class MarketplaceListingAdapter implements MarketplaceListingPort {

    private final EventListingApi listings;
    private final EventApi events;

    @Override
    public UUID saveDraftListing(SaveDraftListingRequest r) {
        var listing = new EventListingApi.EventListing(UUID.fromString(r.promoterId()), r.title(), r.description(), List.copyOf(r.genres()),
                r.ticketPrice(), r.currency(), r.totalCapacity(), r.eventDate(),
                r.venueId() != null ? UUID.fromString(r.venueId()) : null,
                r.artistIds() != null ? r.artistIds().stream().map(UUID::fromString).toList() : List.of(),
                r.coverImageFile());
        if (r.existingMarketplaceEventId() == null) return listings.create(listing);
        listings.update(r.existingMarketplaceEventId(), listing);
        return r.existingMarketplaceEventId();
    }

    @Override
    public void publish(UUID marketplaceEventId, String promoterId) {
        listings.publish(marketplaceEventId, UUID.fromString(promoterId));
    }

    @Override
    public Optional<DraftListingSnapshot> findDraftListing(UUID marketplaceEventId, String promoterId) {
        return events.find(marketplaceEventId)
                .filter(event -> event.promoterId().toString().equals(promoterId))
                .map(event -> new DraftListingSnapshot(
                        event.genres().stream().map(Enum::name).collect(Collectors.toSet()),
                        event.price(), event.currency(), event.totalCapacity(),
                        event.venue() != null && event.venue().id() != null ? event.venue().id().toString() : null,
                        event.description(),
                        event.artistIds().stream().map(UUID::toString).toList()));
    }
}
