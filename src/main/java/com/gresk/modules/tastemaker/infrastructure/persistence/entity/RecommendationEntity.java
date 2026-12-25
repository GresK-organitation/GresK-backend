package com.gresk.modules.tastemaker.infrastructure.persistence.entity;

import com.gresk.modules.tastemaker.domain.model.RecommendationStatus;
import com.gresk.modules.tastemaker.domain.model.RecommendationTargetType;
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
@Table(name = "recommendations")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RecommendationEntity {

    @Id
    private UUID id;

    @Column(name = "tastemaker_id", nullable = false, updatable = false)
    private UUID tastemakerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", length = 20, nullable = false, updatable = false)
    private RecommendationTargetType targetType;

    @Column(name = "target_id", nullable = false, updatable = false)
    private UUID targetId;

    @Column(length = 1000, updatable = false)
    private String note;

    @Column(nullable = false, updatable = false)
    private boolean sponsored;

    @Column(name = "sponsor_name", length = 150, updatable = false)
    private String sponsorName;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private RecommendationStatus status;

    @Column(name = "conflict_of_interest", nullable = false)
    private boolean conflictOfInterest;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "retracted_at")
    private Instant retractedAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private Long version;

    public void update(RecommendationEntity changed) {
        status = changed.status;
        conflictOfInterest = changed.conflictOfInterest;
        publishedAt = changed.publishedAt;
        retractedAt = changed.retractedAt;
        updatedAt = changed.updatedAt;
    }
}
