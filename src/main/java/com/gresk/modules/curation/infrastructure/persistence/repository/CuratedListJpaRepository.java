package com.gresk.modules.curation.infrastructure.persistence.repository;

import com.gresk.modules.curation.domain.model.ListVisibility;
import com.gresk.modules.curation.infrastructure.persistence.entity.CuratedListEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface CuratedListJpaRepository extends JpaRepository<CuratedListEntity, UUID> {

    Page<CuratedListEntity> findByOwnerId(UUID ownerId, Pageable page);

    Page<CuratedListEntity> findByVisibility(ListVisibility visibility, Pageable page);

    @Query("""
            SELECT l FROM CuratedListEntity l JOIN ListFollowerEntity f ON f.listId = l.id
            WHERE f.userId = :user
            ORDER BY f.followedAt DESC, l.id""")
    Page<CuratedListEntity> findFollowedBy(@Param("user") UUID userId, Pageable page);
}
