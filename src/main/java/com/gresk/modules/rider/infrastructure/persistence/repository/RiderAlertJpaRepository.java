package com.gresk.modules.rider.infrastructure.persistence.repository;

import com.gresk.modules.rider.infrastructure.persistence.entity.RiderAlertEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RiderAlertJpaRepository extends JpaRepository<RiderAlertEntity, UUID> {

    Optional<RiderAlertEntity> findByIdAndPromoterId(UUID id, UUID promoterId);

    Page<RiderAlertEntity> findByPromoterIdAndReadFalse(UUID promoterId, Pageable page);
}
