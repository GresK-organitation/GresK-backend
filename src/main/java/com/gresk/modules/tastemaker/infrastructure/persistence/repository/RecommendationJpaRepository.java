package com.gresk.modules.tastemaker.infrastructure.persistence.repository;

import com.gresk.modules.tastemaker.domain.model.RecommendationStatus;
import com.gresk.modules.tastemaker.infrastructure.persistence.entity.RecommendationEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RecommendationJpaRepository extends JpaRepository<RecommendationEntity, UUID> {

    List<RecommendationEntity> findByTastemakerId(UUID tastemakerId, Pageable pageable);

    List<RecommendationEntity> findByTastemakerIdInAndStatusOrderByPublishedAtDesc(
            List<UUID> tastemakerIds, RecommendationStatus status, Pageable pageable);
}
