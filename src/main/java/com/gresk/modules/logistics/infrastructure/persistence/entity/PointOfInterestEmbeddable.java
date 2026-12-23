package com.gresk.modules.logistics.infrastructure.persistence.entity;

import com.gresk.modules.logistics.domain.model.valueobject.PoiCategory;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class PointOfInterestEmbeddable {

    @Column(name = "poi_name", nullable = false) private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "poi_category", nullable = false, length = 20)
    private PoiCategory category;

    @Column(name = "poi_address") private String address;
    @Column(name = "poi_latitude") private Double latitude;
    @Column(name = "poi_longitude") private Double longitude;
    @Column(name = "poi_notes", columnDefinition = "TEXT") private String notes;
    @Column(nullable = false) private int position;
}
