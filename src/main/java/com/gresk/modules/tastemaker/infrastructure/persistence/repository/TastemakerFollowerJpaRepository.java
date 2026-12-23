package com.gresk.modules.tastemaker.infrastructure.persistence.repository;

import com.gresk.modules.tastemaker.infrastructure.persistence.entity.TastemakerFollowerEntity;
import com.gresk.modules.tastemaker.infrastructure.persistence.entity.TastemakerFollowerId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface TastemakerFollowerJpaRepository extends JpaRepository<TastemakerFollowerEntity, TastemakerFollowerId> {

    @Modifying
    @Query(value = """
            INSERT INTO tastemaker_followers (tastemaker_id, user_id, followed_at) VALUES (:tastemaker, :user, :now)
            ON CONFLICT DO NOTHING""", nativeQuery = true)
    void insertIfMissing(@Param("tastemaker") UUID tastemakerId, @Param("user") UUID userId, @Param("now") Instant now);

    @Modifying
    @Query("DELETE FROM TastemakerFollowerEntity f WHERE f.tastemakerId = :tastemaker AND f.userId = :user")
    void deleteFollow(@Param("tastemaker") UUID tastemakerId, @Param("user") UUID userId);

    Page<TastemakerFollowerEntity> findByTastemakerId(UUID tastemakerId, Pageable page);

    Page<TastemakerFollowerEntity> findByUserId(UUID userId, Pageable page);
}
