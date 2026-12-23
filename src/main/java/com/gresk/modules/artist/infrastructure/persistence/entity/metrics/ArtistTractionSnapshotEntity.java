package com.gresk.modules.artist.infrastructure.persistence.entity.metrics;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Sin {@code @Version}: una medición se inserta y no se modifica nunca. */
@Entity
@Immutable
@Table(name = "artist_traction_snapshot")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ArtistTractionSnapshotEntity {

    @Id
    private UUID id;

    @Column(name = "artist_id", nullable = false)
    private UUID artistId;

    @Column(name = "snapshot_date", nullable = false)
    private LocalDate snapshotDate;

    @Column(name = "bandsintown_followers")
    private Integer bandsintownFollowers;

    @Column(name = "bandsintown_upcoming_shows")
    private Integer bandsintownUpcomingShows;

    @ElementCollection
    @CollectionTable(name = "artist_traction_city_audience", joinColumns = @JoinColumn(name = "snapshot_id"))
    @Builder.Default
    private List<CityAudienceEmbeddable> cityAudience = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
