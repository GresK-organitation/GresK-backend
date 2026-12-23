package com.gresk.modules.curation.infrastructure.persistence.entity;

import com.gresk.modules.curation.domain.model.ListedEntryType;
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

/** No lleva versión propia: solo cambia con su lista, que sí la lleva. */
@Entity
@Table(name = "curated_list_items")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CuratedListItemEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "list_id", nullable = false, updatable = false)
    private CuratedListEntity list;

    @Enumerated(EnumType.STRING)
    @Column(name = "entry_type", length = 20, nullable = false, updatable = false)
    private ListedEntryType entryType;

    @Column(name = "entry_id", nullable = false, updatable = false)
    private UUID entryId;

    @Column(nullable = false)
    private int position;

    @Column(name = "added_at", nullable = false, updatable = false)
    private Instant addedAt;

    void attachTo(CuratedListEntity owner) {
        list = owner;
    }

    void moveTo(int newPosition) {
        position = newPosition;
    }
}
