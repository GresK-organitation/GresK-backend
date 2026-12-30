package com.gresk.modules.logistics.infrastructure.persistence.entity;

import com.gresk.shared.infrastructure.persistence.ChildRows;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "itineraries")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ItineraryEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "tour_id", updatable = false, nullable = false) private UUID tourId;
    @Column(name = "promoter_id", updatable = false, nullable = false) private UUID promoterId;

    // Un trayecto solo cambia a través de su itinerario: el `version` de aquí lo protege también a él
    @OneToMany(mappedBy = "itinerary", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("departureAt")
    @BatchSize(size = 100)
    @Builder.Default
    private List<ItinerarySegmentEntity> segments = new ArrayList<>();

    @Version
    private Long version;

    @Column(name = "created_at", updatable = false, nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    public void update(ItineraryEntity changed) {
        updatedAt = changed.updatedAt;
        ChildRows.replace(segments, changed.segments, ItinerarySegmentEntity::getId, ItinerarySegmentEntity::update, segment -> segment.in(this));
    }
}
