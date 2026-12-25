package com.gresk.modules.trends.infrastructure.persistence.entity;

import com.gresk.modules.trends.domain.model.ChronicleStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "chronicles")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ChronicleEntity {

    @Id
    private UUID id;

    @Column(name = "feed_source_id", nullable = false, updatable = false) private UUID feedSourceId;
    @Column(nullable = false, updatable = false, length = 500) private String guid;
    @Column(nullable = false, updatable = false, length = 500) private String title;
    @Column(nullable = false, updatable = false, length = 250) private String excerpt;
    @Column(nullable = false, updatable = false, unique = true, length = 2048) private String link;
    @Column(name = "source_name", nullable = false, updatable = false, length = 150) private String sourceName;
    @Column(name = "source_url", updatable = false, length = 2048) private String sourceUrl;
    @Column(name = "original_published_at", nullable = false, updatable = false) private Instant originalPublishedAt;
    @Column(name = "ingested_at", nullable = false, updatable = false) private Instant ingestedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ChronicleStatus status;

    @Version
    private Long version;

    /** Lo único que cambia de una crónica. */
    public void changeStatus(ChronicleStatus newStatus) {
        status = newStatus;
    }
}
