package com.gresk.modules.finance.infrastructure.persistence.repository;

import com.gresk.modules.finance.infrastructure.persistence.entity.InvoiceEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface InvoiceJpaRepository extends JpaRepository<InvoiceEntity, UUID> {

    Optional<InvoiceEntity> findByIdAndPromoterId(UUID id, UUID promoterId);

    boolean existsByRectifiedInvoiceId(UUID rectifiedInvoiceId);

    Page<InvoiceEntity> findByEventIdAndPromoterId(UUID eventId, UUID promoterId, Pageable pageable);
}
