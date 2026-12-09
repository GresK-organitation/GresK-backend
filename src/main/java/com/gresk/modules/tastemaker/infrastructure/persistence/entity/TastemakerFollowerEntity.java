package com.gresk.modules.tastemaker.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tastemaker_followers")
@IdClass(TastemakerFollowerId.class)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class TastemakerFollowerEntity {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tastemaker_id", nullable = false)
    private TastemakerProfileEntity tastemaker;

    @Id
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "followed_at", nullable = false, updatable = false)
    private Instant followedAt;
}
