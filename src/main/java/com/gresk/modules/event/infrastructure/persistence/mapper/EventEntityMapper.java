package com.gresk.modules.event.infrastructure.persistence.mapper;

import com.gresk.modules.event.domain.model.Capacity;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventRatingStats;
import com.gresk.modules.event.domain.model.FlashDeal;
import com.gresk.modules.event.domain.model.Price;
import com.gresk.modules.event.domain.model.VenueSnapshot;
import com.gresk.modules.event.infrastructure.persistence.entity.EventEntity;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.VenueId;
import com.gresk.shared.domain.valueobject.AssetId;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;

@Component
public class EventEntityMapper {

    public Event toDomain(EventEntity e) {
        return Event.reconstitute(new EventId(e.getId()), PromoterId.of(e.getPromoterId()), e.getCreatedAt(), e.getTitle(),
                e.getDescription(), e.getStatus(), e.getGenres(), price(e.getAmount(), e.getCurrency()),
                e.getTicketVatRate(), price(e.getDiscountedAmount(), e.getCurrency()), flashDeal(e),
                e.getTotalCapacity() != null ? new Capacity(e.getTotalCapacity(), e.getAvailableCapacity()) : null,
                e.getEventDate(), venue(e), e.getRevealAt(), cover(e.getCoverImageAssetId()), e.getArtistIds(), ratings(e));
    }

    public EventEntity toEntity(Event event) {
        var entity = EventEntity.builder()
                .id(event.getId().value())
                .promoterId(event.getPromoterId().value())
                .createdAt(event.getCreatedAt())
                .updatedAt(Instant.now())
                .title(event.getTitle())
                .description(event.getDescription())
                .status(event.getStatus())
                .genres(new HashSet<>(event.getGenres()))
                .ticketVatRate(event.getTicketVatRate())
                .eventDate(event.getEventDate())
                .revealAt(event.getRevealAt())
                .coverImageAssetId(event.getCoverImage() != null ? event.getCoverImage().value() : null)
                .artistIds(new ArrayList<>(event.getArtistIds()));
        if (event.getPrice() != null) {
            entity.amount(event.getPrice().amount()).currency(event.getPrice().currency());
        }
        if (event.getDiscountedPrice() != null) {
            entity.discountedAmount(event.getDiscountedPrice().amount());
        }
        if (event.getCapacity() != null) {
            entity.totalCapacity(event.getCapacity().total()).availableCapacity(event.getCapacity().available());
        }
        if (event.getFlashDeal() != null) copy(event.getFlashDeal(), entity);
        if (event.getVenue() != null) copy(event.getVenue(), entity);
        copy(event.getRatingStats(), entity);
        return entity.build();
    }

    private static void copy(FlashDeal deal, EventEntity.EventEntityBuilder entity) {
        entity.flashDealEnabled(true)
                .flashDealPrice(deal.price())
                .flashDealDiscountPercent(deal.percent())
                .flashDealHoursThreshold(deal.hoursThreshold())
                .flashDealDurationHours(deal.durationHours())
                .flashDealApplied(deal.applied())
                .flashDealEndsAt(deal.endsAt());
    }

    private static void copy(VenueSnapshot venue, EventEntity.EventEntityBuilder entity) {
        entity.venueId(venue.venueId() != null ? venue.venueId().value() : null)
                .venueNameSnapshot(venue.venueName())
                .venueStreetSnapshot(venue.street())
                .venueCitySnapshot(venue.city())
                .venueCountrySnapshot(venue.country())
                .venueLatitudeSnapshot(venue.latitude())
                .venueLongitudeSnapshot(venue.longitude());
    }

    private static void copy(EventRatingStats ratings, EventEntity.EventEntityBuilder entity) {
        entity.reviewCount(ratings.reviewCount())
                .avgOverallRating(ratings.avgOverallRating())
                .avgArtistRating(ratings.avgArtistRating())
                .avgSoundRating(ratings.avgSoundRating())
                .avgAmbienceRating(ratings.avgAmbienceRating())
                .avgVenueRating(ratings.avgVenueRating())
                .avgSetlistRating(ratings.avgSetlistRating());
    }

    private static Price price(BigDecimal amount, String currency) {
        return amount != null ? new Price(amount, currency) : null;
    }

    private static FlashDeal flashDeal(EventEntity e) {
        return !e.isFlashDealEnabled() ? null : new FlashDeal(e.getFlashDealPrice(), e.getFlashDealDiscountPercent(),
                e.getFlashDealHoursThreshold(), e.getFlashDealDurationHours(), e.isFlashDealApplied(), e.getFlashDealEndsAt());
    }

    private static VenueSnapshot venue(EventEntity e) {
        if (e.getVenueId() == null && e.getVenueNameSnapshot() == null) return null;
        return new VenueSnapshot(e.getVenueId() != null ? new VenueId(e.getVenueId()) : null, e.getVenueNameSnapshot(),
                e.getVenueStreetSnapshot(), e.getVenueCitySnapshot(), e.getVenueCountrySnapshot(), e.getVenueLatitudeSnapshot(),
                e.getVenueLongitudeSnapshot());
    }

    private static AssetId cover(String assetId) {
        return assetId == null || assetId.isBlank() ? null : AssetId.reconstitute(assetId);
    }

    private static EventRatingStats ratings(EventEntity e) {
        if (e.getReviewCount() == null || e.getReviewCount() == 0) return EventRatingStats.empty();
        return new EventRatingStats(e.getReviewCount(), orZero(e.getAvgOverallRating()), orZero(e.getAvgArtistRating()),
                orZero(e.getAvgSoundRating()), orZero(e.getAvgAmbienceRating()), orZero(e.getAvgVenueRating()),
                orZero(e.getAvgSetlistRating()));
    }

    private static double orZero(Double average) {
        return average != null ? average : 0;
    }
}
