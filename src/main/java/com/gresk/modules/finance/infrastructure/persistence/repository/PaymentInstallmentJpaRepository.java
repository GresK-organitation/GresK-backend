package com.gresk.modules.finance.infrastructure.persistence.repository;

import com.gresk.modules.finance.infrastructure.persistence.entity.PaymentInstallmentEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentInstallmentJpaRepository extends JpaRepository<PaymentInstallmentEntity, UUID> {

    Optional<PaymentInstallmentEntity> findByIdAndPromoterId(UUID id, UUID promoterId);

    Page<PaymentInstallmentEntity> findByContractIdAndPromoterId(UUID contractId, UUID promoterId, Pageable pageable);

    List<PaymentInstallmentEntity> findByContractIdOrderByDueDateAscIdAsc(UUID contractId);

    List<PaymentInstallmentEntity> findByReplacedBySettlementId(UUID settlementId);

    List<PaymentInstallmentEntity> findBySettlementId(UUID settlementId);

    List<PaymentInstallmentEntity> findByContractIdInAndPromoterIdOrderByDueDateAscIdAsc(Collection<UUID> contractIds, UUID promoterId);
}
