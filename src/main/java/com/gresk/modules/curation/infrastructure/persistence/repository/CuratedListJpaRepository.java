package com.gresk.modules.curation.infrastructure.persistence.repository;

import com.gresk.modules.curation.domain.model.ListVisibility;
import com.gresk.modules.curation.infrastructure.persistence.entity.CuratedListEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

public interface CuratedListJpaRepository extends JpaRepository<CuratedListEntity, UUID> {

    Page<CuratedListEntity> findByOwnerId(UUID ownerId, Pageable page);

    @Query("SELECT l FROM CuratedListEntity l WHERE l.visibility = :visibility AND l.ownerId NOT IN :hidden")
    Page<CuratedListEntity> findVisible(@Param("visibility") ListVisibility visibility, @Param("hidden") Collection<UUID> hiddenOwners,
                                        Pageable page);

    @Query("SELECT DISTINCT l.ownerId FROM CuratedListEntity l WHERE l.visibility = :visibility")
    Set<UUID> findOwners(@Param("visibility") ListVisibility visibility);

    @Query("SELECT DISTINCT l.ownerId FROM CuratedListEntity l JOIN ListFollowerEntity f ON f.listId = l.id WHERE f.userId = :user")
    Set<UUID> findOwnersFollowedBy(@Param("user") UUID userId);

    @Query("""
            SELECT l FROM CuratedListEntity l JOIN ListFollowerEntity f ON f.listId = l.id
            WHERE f.userId = :user AND (l.ownerId = :user OR (l.visibility = PUBLIC AND l.ownerId NOT IN :hidden))
            ORDER BY f.followedAt DESC, l.id""")
    Page<CuratedListEntity> findFollowedBy(@Param("user") UUID userId, @Param("hidden") Collection<UUID> hiddenOwners, Pageable page);
}
