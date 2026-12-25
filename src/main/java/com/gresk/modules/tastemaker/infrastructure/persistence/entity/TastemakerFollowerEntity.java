package com.gresk.modules.tastemaker.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/** Se crea y se borra, pero no cambia: por eso no lleva versión. */
@Entity
@Table(name = "tastemaker_followers")
@IdClass(TastemakerFollowerId.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TastemakerFollowerEntity {

    @Id
    @Column(name = "tastemaker_id")
    private UUID tastemakerId;

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "followed_at", nullable = false, updatable = false)
    private Instant followedAt;
}
