package com.gresk.modules.finance.infrastructure.persistence.repository;

import com.gresk.modules.finance.infrastructure.persistence.entity.SupplierInvoiceEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface SupplierInvoiceJpaRepository extends JpaRepository<SupplierInvoiceEntity, UUID> {

    Optional<SupplierInvoiceEntity> findByIdAndPromoterId(UUID id, UUID promoterId);

    boolean existsByCostLineId(UUID costLineId);

    @Query("""
            SELECT COUNT(i) > 0 FROM SupplierInvoiceEntity i WHERE i.promoterId = :promoterId
            AND LOWER(TRIM(i.supplierName)) = LOWER(TRIM(:supplierName)) AND LOWER(TRIM(i.supplierInvoiceNumber)) = LOWER(TRIM(:invoiceNumber))""")
    boolean existsByNumber(UUID promoterId, String supplierName, String invoiceNumber);

    Page<SupplierInvoiceEntity> findByEventIdAndPromoterId(UUID eventId, UUID promoterId, Pageable pageable);
}
