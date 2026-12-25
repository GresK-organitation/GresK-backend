package com.gresk.modules.finance.infrastructure.persistence.repository;

import com.gresk.modules.finance.domain.model.SettlementStatus;
import com.gresk.modules.finance.infrastructure.persistence.entity.SettlementEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SettlementJpaRepository extends JpaRepository<SettlementEntity, UUID> {

    Optional<SettlementEntity> findByIdAndPromoterId(UUID id, UUID promoterId);

    Optional<SettlementEntity> findFirstByAgreementIdAndStatusNotOrderByCalculatedAtDesc(UUID agreementId, SettlementStatus excluded);

    /** La última calculada, primero. */
    @Query("""
            SELECT a.contractId AS contractId, s AS settlement
            FROM SettlementEntity s JOIN SettlementAgreementEntity a ON a.id = s.agreementId
            WHERE a.contractId IN :contractIds AND a.promoterId = :promoterId AND a.status = SettlementAgreementStatus.ACTIVE
              AND s.status <> SettlementStatus.VOIDED
            ORDER BY s.calculatedAt DESC, s.id""")
    List<ContractSettlementRow> findCurrentByContracts(@Param("contractIds") Collection<UUID> contractIds, @Param("promoterId") UUID promoterId);

    interface ContractSettlementRow {
        UUID getContractId();
        SettlementEntity getSettlement();
    }

    Page<SettlementEntity> findByPromoterId(UUID promoterId, Pageable pageable);
}
