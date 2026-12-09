package com.gresk.modules.tastemaker.infrastructure.persistence.repository;

import com.gresk.modules.tastemaker.infrastructure.persistence.entity.RecommendationAttributionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RecommendationAttributionJpaRepository extends JpaRepository<RecommendationAttributionEntity, UUID> {

    List<RecommendationAttributionEntity> findByTastemakerId(UUID tastemakerId);
}
