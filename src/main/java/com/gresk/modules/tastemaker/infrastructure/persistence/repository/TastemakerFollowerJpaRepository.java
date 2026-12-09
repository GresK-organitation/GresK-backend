package com.gresk.modules.tastemaker.infrastructure.persistence.repository;

import com.gresk.modules.tastemaker.infrastructure.persistence.entity.TastemakerFollowerEntity;
import com.gresk.modules.tastemaker.infrastructure.persistence.entity.TastemakerFollowerId;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public interface TastemakerFollowerJpaRepository extends JpaRepository<TastemakerFollowerEntity, TastemakerFollowerId> {

    boolean existsByTastemaker_IdAndUserId(UUID tastemakerId, UUID userId);

    @Transactional
    void deleteByTastemaker_IdAndUserId(UUID tastemakerId, UUID userId);

    long countByTastemaker_Id(UUID tastemakerId);

    List<TastemakerFollowerEntity> findByTastemaker_Id(UUID tastemakerId, Pageable pageable);

    long countByUserId(UUID userId);

    List<TastemakerFollowerEntity> findByUserId(UUID userId, Pageable pageable);
}
