package com.gresk.modules.event.application.dto;

import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.VenueSnapshot;
import com.gresk.modules.event.domain.port.out.EventArtistQueryPort;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class EventResponseMapper {

    private final ImageUrlResolverPort imageUrlResolver;
    private final EventArtistQueryPort eventArtistQueryPort;

    public EventResponse toResponse(Event event) {
        VenueSnapshot venue = event.getVenueSnapshot();

        String coverImageUrl = imageUrlResolver.resolveOrDefault(event.getCoverImage());

        Map<UUID, EventArtistQueryPort.ArtistSummary> artistSummaries =
                eventArtistQueryPort.findArtistSummaries(Set.copyOf(event.getArtistIds()));

        List<EventResponse.ArtistSummaryResponse> artists = event.getArtistIds().stream()
                .map(artistSummaries::get)
                .filter(java.util.Objects::nonNull)
                .map(a -> new EventResponse.ArtistSummaryResponse(
                        a.artistId().toString(),
                        a.name(),
                        (a.imageAssetId() != null && !a.imageAssetId().isBlank())
                                ? imageUrlResolver.resolveOrDefault(AssetId.of(a.imageAssetId()))
                                : null))
                .toList();

        return new EventResponse(
                event.getId().toString(),
                event.getTitle(),
                event.getDescription(),
                event.getPromoterId().toString(),
                event.getStatus().name(),
                // genres
                event.getGenres().stream().map(Enum::name).toList(),
                // precio original
                event.getPrice() != null ? event.getPrice().amount()   : null,
                // precio con descuento
                event.getDiscountedPrice() != null ? event.getDiscountedPrice().amount() : null,
                // currency
                event.getPrice() != null ? event.getPrice().currency() : null,
                // aforo
                event.getCapacity() != null ? event.getCapacity().total()     : null,
                event.getCapacity() != null ? event.getCapacity().available() : null,
                // fechas
                event.getEventDate(),
                event.getRevealAt(),
                event.getCreatedAt(),
                // ubicación
                venue != null ? venue.venueId().toString() : null,
                venue != null ? venue.street()    : null,
                venue != null ? venue.city()      : null,
                venue != null ? venue.country()   : null,
                venue != null ? venue.venueName() : null,
                venue != null ? venue.latitude()  : null,
                venue != null ? venue.longitude() : null,
                // imagen de portada
                coverImageUrl,
                // artistas
                artists,
                // flash deal
                event.isFlashDealEnabled(),
                event.getFlashDealHoursThreshold(),
                event.getFlashDealDiscountPercent(),
                event.isFlashDealApplied(),
                event.getFlashDealPrice(),
                event.getFlashDealDurationHours(),
                event.getFlashDealEndsAt()
        );
    }
}
