package com.gresk.modules.journal.infrastructure.persistence.entity;

import com.gresk.modules.journal.domain.model.JournalMediaType;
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

/** Se añade y se quita, pero no cambia: por eso no lleva versión. */
@Entity
@Table(name = "journal_entry_media")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class JournalEntryMediaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entry_id", nullable = false, updatable = false)
    private JournalEntryEntity entry;

    @Enumerated(EnumType.STRING)
    @Column(name = "media_type", length = 10, nullable = false, updatable = false)
    private JournalMediaType mediaType;

    @Column(name = "asset_id", nullable = false, updatable = false)
    private String assetId;

    @Column(name = "display_order", nullable = false, updatable = false)
    private int displayOrder;

    @Column(name = "duration_seconds", updatable = false)
    private Integer durationSeconds;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    void attachTo(JournalEntryEntity owner) {
        entry = owner;
    }
}
