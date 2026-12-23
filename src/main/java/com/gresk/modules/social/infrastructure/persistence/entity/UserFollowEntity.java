package com.gresk.modules.social.infrastructure.persistence.entity;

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
@Table(name = "user_follows")
@IdClass(UserFollowId.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserFollowEntity {

    @Id
    @Column(name = "follower_id")
    private UUID followerId;

    @Id
    @Column(name = "followee_id")
    private UUID followeeId;

    @Column(name = "followed_at", nullable = false, updatable = false)
    private Instant followedAt;
}
