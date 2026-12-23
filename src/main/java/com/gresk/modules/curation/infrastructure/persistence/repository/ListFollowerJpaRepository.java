package com.gresk.modules.curation.infrastructure.persistence.repository;

import com.gresk.modules.curation.infrastructure.persistence.entity.ListFollowerEntity;
import com.gresk.modules.curation.infrastructure.persistence.entity.ListFollowerId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface ListFollowerJpaRepository extends JpaRepository<ListFollowerEntity, ListFollowerId> {

    @Modifying
    @Query(value = """
            INSERT INTO list_followers (list_id, user_id, followed_at) VALUES (:list, :user, :now)
            ON CONFLICT DO NOTHING""", nativeQuery = true)
    void insertIfMissing(@Param("list") UUID listId, @Param("user") UUID userId, @Param("now") Instant now);

    @Modifying
    @Query("DELETE FROM ListFollowerEntity f WHERE f.listId = :list AND f.userId = :user")
    void deleteFollow(@Param("list") UUID listId, @Param("user") UUID userId);

    Page<ListFollowerEntity> findByListId(UUID listId, Pageable page);
}
