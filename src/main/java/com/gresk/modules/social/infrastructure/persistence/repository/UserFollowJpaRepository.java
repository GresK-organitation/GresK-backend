package com.gresk.modules.social.infrastructure.persistence.repository;

import com.gresk.modules.social.infrastructure.persistence.entity.UserFollowEntity;
import com.gresk.modules.social.infrastructure.persistence.entity.UserFollowId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface UserFollowJpaRepository extends JpaRepository<UserFollowEntity, UserFollowId> {

    @Modifying
    @Query(value = """
            INSERT INTO user_follows (follower_id, followee_id, followed_at) VALUES (:follower, :followee, :now)
            ON CONFLICT DO NOTHING""", nativeQuery = true)
    int insertIfMissing(@Param("follower") UUID followerId, @Param("followee") UUID followeeId, @Param("now") Instant now);

    @Modifying
    @Query("DELETE FROM UserFollowEntity f WHERE f.followerId = :follower AND f.followeeId = :followee")
    int deleteFollow(@Param("follower") UUID followerId, @Param("followee") UUID followeeId);

    @Query("SELECT f.followeeId FROM UserFollowEntity f WHERE f.followerId = :follower AND f.followeeId IN :followees")
    List<UUID> findFolloweeIds(@Param("follower") UUID followerId, @Param("followees") Collection<UUID> followeeIds);

    long countByFolloweeId(UUID followeeId);

    long countByFollowerId(UUID followerId);

    Page<UserFollowEntity> findByFolloweeId(UUID followeeId, Pageable page);

    Page<UserFollowEntity> findByFollowerId(UUID followerId, Pageable page);
}
