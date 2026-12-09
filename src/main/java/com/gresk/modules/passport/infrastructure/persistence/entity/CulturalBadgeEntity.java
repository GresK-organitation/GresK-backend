package com.gresk.modules.passport.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "cultural_badges", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "badge_type"}))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CulturalBadgeEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "badge_type", nullable = false, length = 30)
    private String badgeType;

    @Column(name = "earned_at", nullable = false, updatable = false)
    private Instant earnedAt;

    @Column(name = "criteria_snapshot", length = 500)
    private String criteriaSnapshot;
}
