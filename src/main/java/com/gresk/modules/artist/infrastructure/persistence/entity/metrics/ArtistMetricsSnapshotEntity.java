package com.gresk.modules.artist.infrastructure.persistence.entity.metrics;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Sin {@code @Version}: una medición se inserta y no se modifica nunca. */
@Entity
@Immutable
@Table(name = "artist_metrics_snapshot")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ArtistMetricsSnapshotEntity {

    @Id
    private UUID id;

    @Column(name = "artist_id", nullable = false)
    private UUID artistId;

    @Column(name = "snapshot_date", nullable = false)
    private LocalDate snapshotDate;

    @Column(name = "spotify_popularity")
    private Integer spotifyPopularity;

    @Column(name = "spotify_followers")
    private Integer spotifyFollowers;

    @Column(name = "last_release_date")
    private LocalDate lastReleaseDate;

    @Column(name = "total_releases")
    private Integer totalReleases;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
