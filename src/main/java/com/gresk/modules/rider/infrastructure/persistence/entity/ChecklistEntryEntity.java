package com.gresk.modules.rider.infrastructure.persistence.entity;

import com.gresk.modules.rider.api.RiderItemCategory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "checklist_entries")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ChecklistEntryEntity {

    @Id
    @Column(name = "entry_id", columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID entryId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "checklist_id", updatable = false, nullable = false)
    private ChecklistEntity checklist;

    /** {@code null} en los puntos anteriores a que se guardara. */
    @Column(name = "item_id") private UUID itemId;

    @Column(nullable = false) private int position;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RiderItemCategory category;

    @Column(nullable = false) private String description;
    @Column(nullable = false) private int quantity;
    @Column(nullable = false) private boolean required;
    @Column(nullable = false) private boolean confirmed;
    @Column(name = "confirmed_at") private Instant confirmedAt;
    @Column(name = "confirmed_notes", columnDefinition = "TEXT") private String confirmedNotes;

    void update(ChecklistEntryEntity changed) {
        itemId = changed.itemId;
        position = changed.position;
        required = changed.required;
        confirmed = changed.confirmed;
        confirmedAt = changed.confirmedAt;
        confirmedNotes = changed.confirmedNotes;
    }

    ChecklistEntryEntity in(ChecklistEntity parent) {
        checklist = parent;
        return this;
    }
}
