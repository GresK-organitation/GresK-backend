package com.gresk.modules.event.infrastructure.persistence;

import com.gresk.shared.domain.id.EventId;
import com.gresk.modules.event.domain.model.*;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.VenueId;
import com.gresk.shared.domain.valueobject.AssetId;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class EventMapper {

    public Event toDomain(EventEntity e) {
        Price price = e.getAmount() != null
                ? new Price(e.getAmount(), e.getCurrency()) : null;

        Price discountedPrice = e.getDiscountedAmount() != null && e.getCurrency() != null
                ? new Price(e.getDiscountedAmount(), e.getCurrency()) : null;

        Capacity capacity = e.getTotalCapacity() != null
                ? new Capacity(e.getTotalCapacity(), e.getAvailableCapacity()) : null;

        VenueSnapshot venueSnapshot = e.getVenueId() != null
                ? new VenueSnapshot(new VenueId(e.getVenueId()), e.getVenueNameSnapshot(), e.getVenueStreetSnapshot(),
                        e.getVenueCitySnapshot(), e.getVenueCountrySnapshot(), e.getVenueLatitudeSnapshot(),
                        e.getVenueLongitudeSnapshot())
                : null;

        AssetId coverImage = (e.getCoverImageAssetId() != null && !e.getCoverImageAssetId().isBlank())
                ? AssetId.reconstitute(e.getCoverImageAssetId()) : null;

        EventRatingStats ratingStats = (e.getReviewCount() != null && e.getReviewCount() > 0)
                ? new EventRatingStats(
                        e.getReviewCount(),
                        e.getAvgOverallRating()  != null ? e.getAvgOverallRating()  : 0.0,
                        e.getAvgArtistRating()   != null ? e.getAvgArtistRating()   : 0.0,
                        e.getAvgSoundRating()    != null ? e.getAvgSoundRating()    : 0.0,
                        e.getAvgAmbienceRating() != null ? e.getAvgAmbienceRating() : 0.0,
                        e.getAvgVenueRating()    != null ? e.getAvgVenueRating()    : 0.0,
                        e.getAvgSetlistRating()  != null ? e.getAvgSetlistRating()  : 0.0)
                : EventRatingStats.empty();

        return Event.reconstitute(
                EventId.of(e.getId().toString()),
                e.getTitle(),
                PromoterId.of(e.getPromoterId().toString()),
                e.getGenres(),
                price,
                discountedPrice,
                capacity,
                e.getEventDate(),
                venueSnapshot,
                e.getRevealAt(),
                coverImage,
                e.getArtistIds(),
                e.getStatus(),
                e.getCreatedAt(),
                ratingStats,
                e.isFlashDealEnabled(),
                e.getFlashDealHoursThreshold(),
                e.getFlashDealDiscountPercent(),
                e.isFlashDealApplied(),
                e.getDescription(),
                e.getFlashDealPrice(),
                e.getFlashDealDurationHours(),
                e.getFlashDealEndsAt()
        ).withVersion(e.getVersion());
    }

    public EventEntity toEntity(Event event) {
        VenueSnapshot venue = event.getVenueSnapshot();

        return EventEntity.builder()
                .id(event.getId().value())
                .version(event.getVersion())
                .title(event.getTitle())
                .description(event.getDescription())
                .promoterId(event.getPromoterId().value())
                .status(event.getStatus())
                .genres(event.getGenres())
                // precio
                .amount(event.getPrice() != null ? event.getPrice().amount()   : null)
                .currency(event.getPrice() != null ? event.getPrice().currency() : null)
                .discountedAmount(event.getDiscountedPrice() != null
                        ? event.getDiscountedPrice().amount() : null)
                // aforo
                .totalCapacity(event.getCapacity() != null ? event.getCapacity().total()     : null)
                .availableCapacity(event.getCapacity() != null ? event.getCapacity().available() : null)
                // fechas
                .eventDate(event.getEventDate())
                .revealAt(event.getRevealAt())
                .createdAt(event.getCreatedAt() != null ? event.getCreatedAt() : Instant.now())
                .updatedAt(Instant.now())
                // ubicación (snapshot del recinto)
                .venueId(venue != null ? venue.venueId().value() : null)
                .venueStreetSnapshot(venue != null ? venue.street()    : null)
                .venueCitySnapshot(venue != null ? venue.city()        : null)
                .venueCountrySnapshot(venue != null ? venue.country()  : null)
                .venueNameSnapshot(venue != null ? venue.venueName()   : null)
                .venueLatitudeSnapshot(venue != null ? venue.latitude()   : null)
                .venueLongitudeSnapshot(venue != null ? venue.longitude() : null)
                // imagen (public_id de Cloudinary)
                .coverImageAssetId(event.getCoverImage() != null && !event.getCoverImage().isEmpty()
                        ? event.getCoverImage().value() : null)
                // artistas (solo FKs, orden de cartel)
                .artistIds(event.getArtistIds())
                // flash deal
                .flashDealEnabled(event.isFlashDealEnabled())
                .flashDealHoursThreshold(event.getFlashDealHoursThreshold())
                .flashDealDiscountPercent(event.getFlashDealDiscountPercent())
                .flashDealApplied(event.isFlashDealApplied())
                .flashDealPrice(event.getFlashDealPrice())
                .flashDealDurationHours(event.getFlashDealDurationHours())
                .flashDealEndsAt(event.getFlashDealEndsAt())
                // rating stats
                .reviewCount(event.getRatingStats().reviewCount())
                .avgOverallRating(event.getRatingStats().avgOverallRating())
                .avgArtistRating(event.getRatingStats().avgArtistRating())
                .avgSoundRating(event.getRatingStats().avgSoundRating())
                .avgAmbienceRating(event.getRatingStats().avgAmbienceRating())
                .avgVenueRating(event.getRatingStats().avgVenueRating())
                .avgSetlistRating(event.getRatingStats().avgSetlistRating())
                .build();
    }
}
