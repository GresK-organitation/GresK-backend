package com.gresk.modules.finance.infrastructure.persistence.adapter;

import com.gresk.modules.finance.domain.model.SupplierInvoice;
import com.gresk.modules.finance.domain.model.SupplierInvoiceId;
import com.gresk.modules.finance.domain.model.valueobject.CostLineId;
import com.gresk.modules.finance.domain.port.out.SupplierInvoiceRepository;
import com.gresk.modules.finance.infrastructure.persistence.entity.SupplierInvoiceEntity;
import com.gresk.modules.finance.infrastructure.persistence.mapper.SupplierInvoiceEntityMapper;
import com.gresk.modules.finance.infrastructure.persistence.repository.SupplierInvoiceJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupplierInvoicePersistenceAdapter implements SupplierInvoiceRepository {

    private final SupplierInvoiceJpaRepository jpa;
    private final SupplierInvoiceEntityMapper mapper;

    @Override
    @Transactional
    public SupplierInvoice save(SupplierInvoice invoice) {
        SupplierInvoiceEntity changed = mapper.toEntity(invoice);
        SupplierInvoiceEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<SupplierInvoice> findByIdAndPromoterId(SupplierInvoiceId id, PromoterId promoterId) {
        return jpa.findByIdAndPromoterId(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public boolean existsByCostLine(CostLineId costLineId) {
        return jpa.existsByCostLineId(costLineId.value());
    }

    @Override
    public boolean existsByNumber(PromoterId promoterId, String supplierName, String invoiceNumber) {
        return jpa.existsByNumber(promoterId.value(), supplierName, invoiceNumber);
    }

    @Override
    public PageResult<SupplierInvoice> findByEvent(EventId eventId, PromoterId promoterId, PageQuery page) {
        Sort newestFirst = Sort.by(Sort.Order.desc("issueDate"), Sort.Order.asc("id"));
        return Pages.toResult(jpa.findByEventIdAndPromoterId(eventId.value(), promoterId.value(), Pages.toPageable(page, newestFirst)), page, mapper::toDomain);
    }
}
