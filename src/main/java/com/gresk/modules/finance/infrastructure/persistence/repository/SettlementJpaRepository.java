package com.gresk.modules.finance.infrastructure.persistence.repository;

import com.gresk.modules.finance.domain.model.SettlementStatus;
import com.gresk.modules.finance.infrastructure.persistence.entity.SettlementEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SettlementJpaRepository extends JpaRepository<SettlementEntity, UUID> {

    Optional<SettlementEntity> findByIdAndPromoterId(UUID id, UUID promoterId);

    Optional<SettlementEntity> findFirstByAgreementIdAndStatusNotOrderByCalculatedAtDesc(UUID agreementId, SettlementStatus excluded);

    Page<SettlementEntity> findByPromoterId(UUID promoterId, Pageable pageable);
}
