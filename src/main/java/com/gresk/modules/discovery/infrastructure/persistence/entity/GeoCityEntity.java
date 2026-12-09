package com.gresk.modules.discovery.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "geo_cities")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GeoCityEntity {

    @Id
    private UUID id;

    @Column(name = "slug", nullable = false, unique = true, length = 150)
    private String slug;

    @Column(name = "display_name", nullable = false, length = 150)
    private String displayName;

    @Column(name = "country_code", nullable = false, length = 2)
    private String countryCode;

    @Column(name = "latitude", nullable = false)
    private Double latitude;

    @Column(name = "longitude", nullable = false)
    private Double longitude;

    @Column(name = "population")
    private Long population;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
