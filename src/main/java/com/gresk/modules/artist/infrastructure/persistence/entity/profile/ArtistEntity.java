package com.gresk.modules.artist.infrastructure.persistence.entity.profile;

import com.gresk.modules.artist.domain.model.profile.ArtistFee;
import com.gresk.modules.artist.domain.model.profile.ArtistStatus;
import com.gresk.modules.artist.domain.model.profile.FeeRange;
import com.gresk.shared.domain.MusicGenre;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "artists")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ArtistEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "promoter_id", nullable = false)
    private UUID promoterId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 150)
    private String origin;

    @ElementCollection
    @BatchSize(size = 100)
    @CollectionTable(name = "artist_genres", joinColumns = @JoinColumn(name = "artist_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "genre", length = 50)
    @Builder.Default
    private Set<MusicGenre> genres = new HashSet<>();

    @Column(name = "image_asset_id", length = 2048)
    private String imageAssetId;

    @Column(length = 600)
    private String bio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ArtistStatus status;

    @Column(length = 100)
    private String fee;

    /** Lectura numérica de `fee` en euros; se recalcula siempre que cambia el texto. */
    @Column(name = "fee_min", precision = 12, scale = 2)
    private BigDecimal feeMin;

    @Column(name = "fee_max", precision = 12, scale = 2)
    private BigDecimal feeMax;

    @Column(length = 50)
    private String followers;

    @ElementCollection
    @BatchSize(size = 100)
    @CollectionTable(name = "artist_tags", joinColumns = @JoinColumn(name = "artist_id"))
    @Column(name = "tag", length = 100)
    @Builder.Default
    private Set<String> tags = new HashSet<>();

    @Column(nullable = false, length = 255)
    private String contact;

    @Column(name = "instagram_url", length = 500)
    private String instagramUrl;

    @Column(name = "spotify_url", length = 500)
    private String spotifyUrl;

    // ── Vinculación con Spotify ───────────────────────────────────────────────

    @Column(name = "spotify_artist_id", length = 50, unique = true)
    private String spotifyArtistId;

    @Column(name = "spotify_name", length = 200)
    private String spotifyName;

    @Column(name = "spotify_image_url", length = 500)
    private String spotifyImageUrl;

    @ElementCollection
    @BatchSize(size = 100)
    @CollectionTable(name = "artist_spotify_genres", joinColumns = @JoinColumn(name = "artist_id"))
    @Column(name = "genre", length = 100)
    @Builder.Default
    private List<String> spotifyGenres = new ArrayList<>();

    @Column(name = "events_played", nullable = false)
    private int eventsPlayed;

    @Column(name = "avg_rating", nullable = false)
    private double avgRating;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private Long version;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public void updateProfile(String name, String origin, Set<MusicGenre> genres,
                               String imageAssetId, String bio) {
        this.name         = name;
        this.origin       = origin;
        this.genres       = new HashSet<>(genres);
        this.imageAssetId = imageAssetId;
        this.bio          = bio;
    }

    public void updateProfessionalInfo(ArtistStatus status, String fee,
                                       String followers, Set<String> tags) {
        this.status    = status;
        this.fee       = fee;
        FeeRange range = ArtistFee.of(fee).range().orElse(null);
        this.feeMin    = range != null ? range.min() : null;
        this.feeMax    = range != null ? range.max() : null;
        this.followers = followers;
        this.tags      = new HashSet<>(tags);
    }

    public void updateContact(String contact, String instagramUrl, String spotifyUrl) {
        this.contact      = contact;
        this.instagramUrl = instagramUrl;
        this.spotifyUrl   = spotifyUrl;
    }

    public void updateSpotifyLink(String spotifyArtistId, String spotifyName,
                                  String spotifyImageUrl, List<String> spotifyGenres) {
        this.spotifyArtistId  = spotifyArtistId;
        this.spotifyName      = spotifyName;
        this.spotifyImageUrl  = spotifyImageUrl;
        this.spotifyGenres    = spotifyGenres != null ? new ArrayList<>(spotifyGenres) : new ArrayList<>();
    }

    public void updateStats(int eventsPlayed, double avgRating) {
        this.eventsPlayed = eventsPlayed;
        this.avgRating    = avgRating;
    }
}
