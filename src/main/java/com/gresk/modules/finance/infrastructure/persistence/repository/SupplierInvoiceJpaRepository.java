package com.gresk.modules.finance.infrastructure.persistence.repository;

import com.gresk.modules.finance.infrastructure.persistence.entity.SupplierInvoiceEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SupplierInvoiceJpaRepository extends JpaRepository<SupplierInvoiceEntity, UUID> {

    Optional<SupplierInvoiceEntity> findByIdAndPromoterId(UUID id, UUID promoterId);

    boolean existsByCostLineId(UUID costLineId);

    Page<SupplierInvoiceEntity> findByEventIdAndPromoterId(UUID eventId, UUID promoterId, Pageable pageable);
}
