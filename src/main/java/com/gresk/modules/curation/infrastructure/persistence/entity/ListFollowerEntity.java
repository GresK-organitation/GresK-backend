package com.gresk.modules.curation.infrastructure.persistence.entity;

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
@Table(name = "list_followers")
@IdClass(ListFollowerId.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ListFollowerEntity {

    @Id
    @Column(name = "list_id")
    private UUID listId;

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "followed_at", nullable = false, updatable = false)
    private Instant followedAt;
}
