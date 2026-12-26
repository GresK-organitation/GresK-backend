package com.gresk.modules.tastemaker.infrastructure.persistence.repository;

import com.gresk.modules.tastemaker.domain.model.RecommendationStatus;
import com.gresk.modules.tastemaker.domain.model.TastemakerStatus;
import com.gresk.modules.tastemaker.infrastructure.persistence.entity.RecommendationEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.UUID;

public interface RecommendationJpaRepository extends JpaRepository<RecommendationEntity, UUID> {

    Page<RecommendationEntity> findByTastemakerId(UUID tastemakerId, Pageable page);

    @Query("""
            SELECT r FROM RecommendationEntity r
            WHERE r.tastemakerId IN :tastemakerIds AND r.status = :status
              AND EXISTS (SELECT t.id FROM TastemakerProfileEntity t WHERE t.id = r.tastemakerId AND t.status = :tastemakerStatus)""")
    Page<RecommendationEntity> findByTastemakers(@Param("tastemakerIds") Collection<UUID> tastemakerIds, @Param("status") RecommendationStatus status,
                                                 @Param("tastemakerStatus") TastemakerStatus tastemakerStatus, Pageable page);
}
