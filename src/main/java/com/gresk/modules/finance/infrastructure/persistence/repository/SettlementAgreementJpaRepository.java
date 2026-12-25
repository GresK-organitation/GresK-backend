package com.gresk.modules.finance.infrastructure.persistence.repository;

import com.gresk.modules.finance.domain.model.SettlementAgreementStatus;
import com.gresk.modules.finance.infrastructure.persistence.entity.SettlementAgreementEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SettlementAgreementJpaRepository extends JpaRepository<SettlementAgreementEntity, UUID> {

    Optional<SettlementAgreementEntity> findByIdAndPromoterId(UUID id, UUID promoterId);

    Optional<SettlementAgreementEntity> findByContractIdAndStatus(UUID contractId, SettlementAgreementStatus status);
}
