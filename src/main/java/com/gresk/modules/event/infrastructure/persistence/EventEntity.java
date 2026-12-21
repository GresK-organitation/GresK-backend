package com.gresk.modules.event.infrastructure.persistence;

import com.gresk.modules.event.domain.model.EventStatus;
import com.gresk.shared.domain.MusicGenre;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "events")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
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

    @Column(name = "promoter_id", nullable = false)
    private UUID promoterId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EventStatus status;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "event_genres", joinColumns = @JoinColumn(name = "event_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "genre")
    @Builder.Default
    private Set<MusicGenre> genres = new HashSet<>();

    // ── Precio original ──────────────────────────────────────────────────────
    @Column(name = "amount", precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "currency", length = 10)
    private String currency;

    // ── Precio con descuento (null si no aplica) ─────────────────────────────
    @Column(name = "discounted_amount", precision = 10, scale = 2)
    private BigDecimal discountedAmount;

    // ── Flash Deal ────────────────────────────────────────────────────────────
    @Column(name = "flash_deal_enabled", nullable = false)
    private boolean flashDealEnabled;

    @Column(name = "flash_deal_hours_threshold")
    private Integer flashDealHoursThreshold;

    @Column(name = "flash_deal_discount_percent")
    private Integer flashDealDiscountPercent;

    @Column(name = "flash_deal_applied", nullable = false)
    private boolean flashDealApplied;

    @Column(name = "flash_deal_price", precision = 10, scale = 2)
    private BigDecimal flashDealPrice;

    @Column(name = "flash_deal_duration_hours")
    private Integer flashDealDurationHours;

    @Column(name = "flash_deal_ends_at")
    private Instant flashDealEndsAt;

    // ── Aforo ────────────────────────────────────────────────────────────────
    @Column(name = "total_capacity")
    private Integer totalCapacity;

    @Column(name = "available_capacity")
    private Integer availableCapacity;

    // ── Fechas (Instant → TIMESTAMPTZ) ───────────────────────────────────────
    @Column(name = "event_date")
    private Instant eventDate;

    @Column(name = "reveal_at")
    private Instant revealAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // ── Ubicación (snapshot congelado del recinto del catálogo global) ───────
    @Column(name = "venue_id")
    private UUID venueId;

    @Column(name = "venue_street_snapshot", length = 255)
    private String venueStreetSnapshot;

    @Column(name = "venue_city_snapshot", length = 100)
    private String venueCitySnapshot;

    @Column(name = "venue_country_snapshot", length = 100)
    private String venueCountrySnapshot;

    @Column(name = "venue_name_snapshot", length = 255)
    private String venueNameSnapshot;

    @Column(name = "venue_latitude_snapshot")
    private Double venueLatitudeSnapshot;

    @Column(name = "venue_longitude_snapshot")
    private Double venueLongitudeSnapshot;

    // ── Imagen de portada ────────────────────────────────────────────────────
    @Column(name = "cover_image_asset_id", length = 512)
    private String coverImageAssetId;

    // ── Artistas (FKs al agregado Artist; orden = orden de cartel) ───────────
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "event_artists", joinColumns = @JoinColumn(name = "event_id"))
    @OrderColumn(name = "position")
    @Column(name = "artist_id")
    @Builder.Default
    private List<UUID> artistIds = new ArrayList<>();

    // ── Rating stats (denormalized community averages) ───────────────────────
    @Column(name = "review_count")
    private Integer reviewCount;

    @Column(name = "avg_overall_rating")
    private Double avgOverallRating;

    @Column(name = "avg_artist_rating")
    private Double avgArtistRating;

    @Column(name = "avg_sound_rating")
    private Double avgSoundRating;

    @Column(name = "avg_ambience_rating")
    private Double avgAmbienceRating;

    @Column(name = "avg_venue_rating")
    private Double avgVenueRating;

    @Column(name = "avg_setlist_rating")
    private Double avgSetlistRating;
}
