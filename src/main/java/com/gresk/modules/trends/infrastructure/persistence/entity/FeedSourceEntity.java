package com.gresk.modules.trends.infrastructure.persistence.entity;

import com.gresk.modules.trends.domain.model.FeedSourceStatus;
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
@Table(name = "feed_sources")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class FeedSourceEntity {

    @Id
    private UUID id;

    @Column(nullable = false, updatable = false, length = 150) private String name;
    @Column(name = "feed_url", nullable = false, updatable = false, unique = true, length = 2048) private String feedUrl;
    @Column(name = "source_url", updatable = false, length = 2048) private String sourceUrl;
    @Column(name = "requested_at", nullable = false, updatable = false) private Instant requestedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FeedSourceStatus status;

    @Column(name = "reviewed_by") private UUID reviewedBy;
    @Column(name = "reviewed_at") private Instant reviewedAt;
    @Column(name = "last_fetched_at") private Instant lastFetchedAt;

    @Version
    private Long version;

    /** Copia la revisión y la última lectura; lo demás no cambia. */
    public void update(FeedSourceEntity changed) {
        status = changed.status;
        reviewedBy = changed.reviewedBy;
        reviewedAt = changed.reviewedAt;
        lastFetchedAt = changed.lastFetchedAt;
    }
}
