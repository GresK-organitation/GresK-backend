package com.gresk.modules.discovery.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "artist_demand_signals")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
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

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;
}
