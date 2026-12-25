package com.gresk.modules.rider.infrastructure.persistence.entity;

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
@Table(name = "event_rider_checklists")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ChecklistEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "event_id", updatable = false, nullable = false, unique = true) private UUID eventId;
    @Column(name = "rider_id", nullable = false) private UUID riderId;
    @Column(name = "alert_sent_at") private Instant alertSentAt;

    // Un punto solo cambia a través de su checklist: el `version` de aquí lo protege también a él
    @OneToMany(mappedBy = "checklist", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    @BatchSize(size = 100)
    @Builder.Default
    private List<ChecklistEntryEntity> items = new ArrayList<>();

    @Version
    private Long version;

    @Column(name = "created_at", updatable = false, nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    public void update(ChecklistEntity changed) {
        riderId = changed.riderId;
        alertSentAt = changed.alertSentAt;
        updatedAt = changed.updatedAt;
        ChildRows.replace(items, changed.items, ChecklistEntryEntity::getEntryId, ChecklistEntryEntity::update, entry -> entry.in(this));
    }
}
