package com.gresk.modules.discovery.infrastructure.persistence.entity;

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
import java.util.UUID;

/** Se escribe una vez y no cambia. */
@Entity
@Immutable
@Table(name = "artist_city_demand_thresholds")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CityDemandThresholdEntity {

    @Id
    private UUID id;

    @Column(name = "artist_id", nullable = false)
    private UUID artistId;

    @Column(name = "city_slug", nullable = false, length = 150)
    private String citySlug;

    @Column(name = "threshold", nullable = false)
    private int threshold;

    @Column(name = "active_count_at_crossing", nullable = false)
    private long activeCountAtCrossing;

    @Column(name = "reached_at", nullable = false)
    private Instant reachedAt;
}
