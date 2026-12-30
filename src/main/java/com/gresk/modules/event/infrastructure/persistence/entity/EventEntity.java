package com.gresk.modules.event.infrastructure.persistence.entity;

import com.gresk.modules.event.domain.model.EventStatus;
import com.gresk.shared.domain.MusicGenre;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "events")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class EventEntity {

    @Id
    private UUID id;

    @Version
    @Column(nullable = false)
    private Long version;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "promoter_id", nullable = false, updatable = false)
    private UUID promoterId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EventStatus status;

    @ElementCollection
    @BatchSize(size = 100)
    @CollectionTable(name = "event_genres", joinColumns = @JoinColumn(name = "event_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "genre")
    private Set<MusicGenre> genres;

    // ── Precio y rebaja ──────────────────────────────────────────────────────

    @Column(precision = 10, scale = 2)                              private BigDecimal amount;
    @Column(length = 10)                                            private String     currency;
    @Column(name = "ticket_vat_rate", nullable = false, precision = 5, scale = 2) private BigDecimal ticketVatRate;
    @Column(name = "discounted_amount", precision = 10, scale = 2)  private BigDecimal discountedAmount;
    @Column(name = "flash_deal_enabled", nullable = false)          private boolean    flashDealEnabled;
    @Column(name = "flash_deal_hours_threshold")                    private Integer    flashDealHoursThreshold;
    @Column(name = "flash_deal_discount_percent")                   private Integer    flashDealDiscountPercent;
    @Column(name = "flash_deal_applied", nullable = false)          private boolean    flashDealApplied;
    @Column(name = "flash_deal_price", precision = 10, scale = 2)   private BigDecimal flashDealPrice;
    @Column(name = "flash_deal_duration_hours")                     private Integer    flashDealDurationHours;
    @Column(name = "flash_deal_ends_at")                            private Instant    flashDealEndsAt;

    @Column(name = "total_capacity")                                private Integer    totalCapacity;
    @Column(name = "available_capacity")                            private Integer    availableCapacity;

    @Column(name = "event_date")                                    private Instant    eventDate;
    @Column(name = "reveal_at")                                     private Instant    revealAt;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant  createdAt;
    @Column(name = "updated_at", nullable = false)                  private Instant    updatedAt;

    // ── Copia de la sala al elegirla ─────────────────────────────────────────

    @Column(name = "venue_id")                                      private UUID       venueId;
    @Column(name = "venue_name_snapshot", length = 255)             private String     venueNameSnapshot;
    @Column(name = "venue_street_snapshot", length = 255)           private String     venueStreetSnapshot;
    @Column(name = "venue_city_snapshot", length = 100)             private String     venueCitySnapshot;
    @Column(name = "venue_country_snapshot", length = 100)          private String     venueCountrySnapshot;
    @Column(name = "venue_latitude_snapshot")                       private Double     venueLatitudeSnapshot;
    @Column(name = "venue_longitude_snapshot")                      private Double     venueLongitudeSnapshot;

    @Column(name = "cover_image_asset_id", length = 512)            private String     coverImageAssetId;

    /** En el orden del cartel. */
    @ElementCollection
    @BatchSize(size = 100)
    @CollectionTable(name = "event_artists", joinColumns = @JoinColumn(name = "event_id"))
    @OrderColumn(name = "position")
    @Column(name = "artist_id")
    private List<UUID> artistIds;

    // ── Medias de las valoraciones ───────────────────────────────────────────

    @Column(name = "review_count")                                  private Integer    reviewCount;
    @Column(name = "avg_overall_rating")                            private Double     avgOverallRating;
    @Column(name = "avg_artist_rating")                             private Double     avgArtistRating;
    @Column(name = "avg_sound_rating")                              private Double     avgSoundRating;
    @Column(name = "avg_ambience_rating")                           private Double     avgAmbienceRating;
    @Column(name = "avg_venue_rating")                              private Double     avgVenueRating;
    @Column(name = "avg_setlist_rating")                            private Double     avgSetlistRating;

    /** Copia todo lo que puede cambiar; las colecciones solo se escriben si son distintas. */
    public void update(EventEntity changed) {
        title                    = changed.title;
        description              = changed.description;
        status                   = changed.status;
        if (!genres.equals(changed.genres)) {
            genres.clear();
            genres.addAll(changed.genres);
        }
        amount                   = changed.amount;
        currency                 = changed.currency;
        ticketVatRate            = changed.ticketVatRate;
        discountedAmount         = changed.discountedAmount;
        flashDealEnabled         = changed.flashDealEnabled;
        flashDealHoursThreshold  = changed.flashDealHoursThreshold;
        flashDealDiscountPercent = changed.flashDealDiscountPercent;
        flashDealApplied         = changed.flashDealApplied;
        flashDealPrice           = changed.flashDealPrice;
        flashDealDurationHours   = changed.flashDealDurationHours;
        flashDealEndsAt          = changed.flashDealEndsAt;
        totalCapacity            = changed.totalCapacity;
        availableCapacity        = changed.availableCapacity;
        eventDate                = changed.eventDate;
        revealAt                 = changed.revealAt;
        updatedAt                = changed.updatedAt;
        venueId                  = changed.venueId;
        venueNameSnapshot        = changed.venueNameSnapshot;
        venueStreetSnapshot      = changed.venueStreetSnapshot;
        venueCitySnapshot        = changed.venueCitySnapshot;
        venueCountrySnapshot     = changed.venueCountrySnapshot;
        venueLatitudeSnapshot    = changed.venueLatitudeSnapshot;
        venueLongitudeSnapshot   = changed.venueLongitudeSnapshot;
        coverImageAssetId        = changed.coverImageAssetId;
        if (!List.copyOf(artistIds).equals(changed.artistIds)) {
            artistIds.clear();
            artistIds.addAll(changed.artistIds);
        }
        reviewCount              = changed.reviewCount;
        avgOverallRating         = changed.avgOverallRating;
        avgArtistRating          = changed.avgArtistRating;
        avgSoundRating           = changed.avgSoundRating;
        avgAmbienceRating        = changed.avgAmbienceRating;
        avgVenueRating           = changed.avgVenueRating;
        avgSetlistRating         = changed.avgSetlistRating;
    }
}
