package com.gresk.modules.finance.infrastructure.persistence.repository;

import com.gresk.modules.finance.api.InvoicedIncome;
import com.gresk.modules.finance.infrastructure.persistence.entity.InvoiceEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvoiceJpaRepository extends JpaRepository<InvoiceEntity, UUID> {

    Optional<InvoiceEntity> findByIdAndPromoterId(UUID id, UUID promoterId);

    boolean existsByRectifiedInvoiceId(UUID rectifiedInvoiceId);

    @Query("""
            SELECT new com.gresk.modules.finance.api.InvoicedIncome(i.eventId, i.currency, SUM(i.subtotal)) FROM InvoiceEntity i
            WHERE i.eventId IN :eventIds AND i.promoterId = :promoterId GROUP BY i.eventId, i.currency""")
    List<InvoicedIncome> sumByEvents(Collection<UUID> eventIds, UUID promoterId);

    Page<InvoiceEntity> findByEventIdAndPromoterId(UUID eventId, UUID promoterId, Pageable pageable);
}
