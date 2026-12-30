package com.gresk.modules.artist.infrastructure.persistence.entity.profile;

import com.gresk.modules.artist.domain.model.profile.ArtistStatus;
import com.gresk.shared.domain.MusicGenre;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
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
import java.util.HashSet;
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
    private UUID id;

    @Column(name = "promoter_id", nullable = false, updatable = false)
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

    /** Lectura numérica de {@code fee} en euros; se recalcula siempre que cambia el texto. */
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

    @Column(nullable = false)
    private String contact;

    @Column(name = "instagram_url", length = 500)
    private String instagramUrl;

    @Column(name = "spotify_url", length = 500)
    private String spotifyUrl;

    @Column(name = "spotify_artist_id", length = 50)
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
    private Set<String> spotifyGenres = new HashSet<>();

    @Column(name = "events_played", nullable = false)
    private int eventsPlayed;

    @Column(name = "avg_rating", nullable = false)
    private double avgRating;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(nullable = false)
    private Long version;

    /** Copia todo menos lo que no cambia nunca: de quién es y cuándo se dio de alta. */
    public void update(ArtistEntity changed) {
        name = changed.name;
        origin = changed.origin;
        replace(genres, changed.genres);
        imageAssetId = changed.imageAssetId;
        bio = changed.bio;
        status = changed.status;
        fee = changed.fee;
        feeMin = changed.feeMin;
        feeMax = changed.feeMax;
        followers = changed.followers;
        replace(tags, changed.tags);
        contact = changed.contact;
        instagramUrl = changed.instagramUrl;
        spotifyUrl = changed.spotifyUrl;
        spotifyArtistId = changed.spotifyArtistId;
        spotifyName = changed.spotifyName;
        spotifyImageUrl = changed.spotifyImageUrl;
        replace(spotifyGenres, changed.spotifyGenres);
        eventsPlayed = changed.eventsPlayed;
        avgRating = changed.avgRating;
        updatedAt = Instant.now();
    }

    /** Solo toca las filas que cambian. */
    private static <T> void replace(Set<T> current, Set<T> changed) {
        current.retainAll(changed);
        current.addAll(changed);
    }
}
