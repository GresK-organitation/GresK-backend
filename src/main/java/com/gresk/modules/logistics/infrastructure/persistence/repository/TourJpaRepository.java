package com.gresk.modules.logistics.infrastructure.persistence.repository;

import com.gresk.modules.logistics.domain.model.TourStatus;
import com.gresk.modules.logistics.infrastructure.persistence.entity.TourEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TourJpaRepository extends JpaRepository<TourEntity, UUID> {

    Optional<TourEntity> findByIdAndPromoterId(UUID id, UUID promoterId);

    Page<TourEntity> findByPromoterId(UUID promoterId, Pageable pageable);

    Page<TourEntity> findByPromoterIdAndStatus(UUID promoterId, TourStatus status, Pageable pageable);
}
