package com.gresk.modules.discovery.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "artist_demand_signals")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class DemandSignalEntity {

    @Id
    private UUID id;

    @Column(name = "artist_id", nullable = false)
    private UUID artistId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "city", nullable = false, length = 100)
    private String city;

    @Column(name = "city_slug", nullable = false, length = 150)
    private String citySlug;

    @Column(name = "country_code", length = 2)
    private String countryCode;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @Column(name = "geo_city_id")
    private UUID geoCityId;

    @Column(name = "source", nullable = false, length = 30)
    private String source;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "withdrawn_at")
    private Instant withdrawnAt;

    @Column(name = "reactivation_count", nullable = false)
    private int reactivationCount;

    @Column(name = "first_raised_at", nullable = false)
    private Instant firstRaisedAt;

    @Column(name = "raised_at", nullable = false)
    private Instant raisedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Version
    private Long version;

    /** Copia lo que puede cambiar. */
    public void update(DemandSignalEntity changed) {
        city = changed.city;
        citySlug = changed.citySlug;
        countryCode = changed.countryCode;
        latitude = changed.latitude;
        longitude = changed.longitude;
        geoCityId = changed.geoCityId;
        source = changed.source;
        status = changed.status;
        withdrawnAt = changed.withdrawnAt;
        reactivationCount = changed.reactivationCount;
        raisedAt = changed.raisedAt;
        updatedAt = changed.updatedAt;
    }
}
