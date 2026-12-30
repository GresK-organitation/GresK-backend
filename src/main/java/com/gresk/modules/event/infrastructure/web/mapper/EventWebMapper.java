package com.gresk.modules.event.infrastructure.web.mapper;

import com.gresk.modules.artist.api.ArtistView;
import com.gresk.modules.event.application.dto.EventDetails;
import com.gresk.modules.event.domain.model.Capacity;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.FlashDeal;
import com.gresk.modules.event.domain.model.Price;
import com.gresk.modules.event.domain.model.VenueSnapshot;
import com.gresk.modules.event.infrastructure.web.dto.EventResponse;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EventWebMapper {

    private final ImageUrlResolverPort imageUrls;

    public EventResponse toResponse(EventDetails details) {
        Event event = details.event();
        Price price = event.getPrice();
        Price discounted = event.getDiscountedPrice();
        Capacity capacity = event.getCapacity();
        VenueSnapshot venue = event.getVenue();
        FlashDeal deal = event.getFlashDeal();
        return new EventResponse(
                event.getId().toString(),
                event.getTitle(),
                event.getDescription(),
                event.getPromoterId().toString(),
                event.getStatus().name(),
                event.getGenres().stream().map(Enum::name).toList(),
                price != null ? price.amount() : null,
                discounted != null ? discounted.amount() : null,
                price != null ? price.currency() : null,
                event.getTicketVatRate(),
                capacity != null ? capacity.total() : null,
                capacity != null ? capacity.available() : null,
                event.getEventDate(),
                event.getRevealAt(),
                event.getCreatedAt(),
                venue != null && venue.venueId() != null ? venue.venueId().toString() : null,
                venue != null ? venue.street() : null,
                venue != null ? venue.city() : null,
                venue != null ? venue.country() : null,
                venue != null ? venue.venueName() : null,
                venue != null ? venue.latitude() : null,
                venue != null ? venue.longitude() : null,
                imageUrls.resolveOrDefault(event.getCoverImage()),
                details.artists().stream().map(this::toResponse).toList(),
                deal != null,
                deal != null ? deal.hoursThreshold() : null,
                deal != null ? deal.percent() : null,
                deal != null && deal.applied(),
                deal != null ? deal.price() : null,
                deal != null ? deal.durationHours() : null,
                deal != null ? deal.endsAt() : null);
    }

    private EventResponse.ArtistSummaryResponse toResponse(ArtistView artist) {
        String image = artist.imageAssetId();
        return new EventResponse.ArtistSummaryResponse(artist.id().toString(), artist.name(),
                image != null && !image.isBlank() ? imageUrls.resolveOrDefault(AssetId.of(image)) : null);
    }
}
