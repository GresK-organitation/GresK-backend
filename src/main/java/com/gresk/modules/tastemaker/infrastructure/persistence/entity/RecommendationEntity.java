package com.gresk.modules.tastemaker.infrastructure.persistence.entity;

import com.gresk.modules.tastemaker.domain.model.RecommendationStatus;
import com.gresk.modules.tastemaker.domain.model.RecommendationTargetType;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "recommendations")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "tastemaker_id", nullable = false)
    private UUID tastemakerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", length = 20, nullable = false)
    private RecommendationTargetType targetType;

    @Column(name = "target_id", nullable = false)
    private UUID targetId;

    @Column(name = "note", length = 1000)
    private String note;

    @Column(name = "sponsored", nullable = false)
    private boolean sponsored;

    @Column(name = "sponsor_name", length = 150)
    private String sponsorName;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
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
}
