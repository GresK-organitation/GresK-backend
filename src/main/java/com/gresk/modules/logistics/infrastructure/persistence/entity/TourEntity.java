package com.gresk.modules.logistics.infrastructure.persistence.entity;

import com.gresk.modules.logistics.domain.model.TourStatus;
import com.gresk.shared.infrastructure.persistence.ChildRows;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "tours")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class TourEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "promoter_id", updatable = false, nullable = false) private UUID promoterId;
    @Column(name = "artist_id", updatable = false, nullable = false) private UUID artistId;
    @Column(nullable = false) private String name;
    @Column(name = "start_date", nullable = false) private LocalDate startDate;
    @Column(name = "end_date", nullable = false) private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TourStatus status;

    @Column(columnDefinition = "TEXT") private String notes;

    @ElementCollection
    @CollectionTable(name = "tour_legs", joinColumns = @JoinColumn(name = "tour_id"))
    @OrderBy("sequenceOrder")
    @BatchSize(size = 100)
    @Builder.Default
    private List<TourLegEmbeddable> legs = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "tour_emergency_contacts", joinColumns = @JoinColumn(name = "tour_id"))
    @OrderBy("position")
    @BatchSize(size = 100)
    @Builder.Default
    private List<EmergencyContactEmbeddable> emergencyContacts = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "tour_points_of_interest", joinColumns = @JoinColumn(name = "tour_id"))
    @OrderBy("position")
    @BatchSize(size = 100)
    @Builder.Default
    private List<PointOfInterestEmbeddable> pointsOfInterest = new ArrayList<>();

    @Version
    private Long version;

    @Column(name = "created_at", updatable = false, nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    public void update(TourEntity changed) {
        name = changed.name;
        startDate = changed.startDate;
        endDate = changed.endDate;
        status = changed.status;
        notes = changed.notes;
        updatedAt = changed.updatedAt;
        ChildRows.replaceValues(legs, changed.legs);
        ChildRows.replaceValues(emergencyContacts, changed.emergencyContacts);
        ChildRows.replaceValues(pointsOfInterest, changed.pointsOfInterest);
    }
}
