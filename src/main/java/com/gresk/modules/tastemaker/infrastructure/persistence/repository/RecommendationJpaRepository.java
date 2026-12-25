package com.gresk.modules.tastemaker.infrastructure.persistence.repository;

import com.gresk.modules.tastemaker.domain.model.RecommendationStatus;
import com.gresk.modules.tastemaker.infrastructure.persistence.entity.RecommendationEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.UUID;

public interface RecommendationJpaRepository extends JpaRepository<RecommendationEntity, UUID> {

    Page<RecommendationEntity> findByTastemakerId(UUID tastemakerId, Pageable page);

    Page<RecommendationEntity> findByTastemakerIdInAndStatus(Collection<UUID> tastemakerIds, RecommendationStatus status, Pageable page);
}
