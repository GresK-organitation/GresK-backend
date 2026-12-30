package com.gresk.modules.finance.infrastructure.persistence.adapter;

import com.gresk.modules.finance.api.InvoicedIncome;
import com.gresk.modules.finance.domain.exception.InvoiceAlreadyRectifiedException;
import com.gresk.modules.finance.domain.model.Invoice;
import com.gresk.modules.finance.domain.model.InvoiceId;
import com.gresk.modules.finance.domain.port.out.InvoiceRepository;
import com.gresk.modules.finance.infrastructure.persistence.entity.InvoiceEntity;
import com.gresk.modules.finance.infrastructure.persistence.mapper.InvoiceEntityMapper;
import com.gresk.modules.finance.infrastructure.persistence.repository.InvoiceJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InvoicePersistenceAdapter implements InvoiceRepository {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("issueDate"), Sort.Order.desc("number"));

    private final InvoiceJpaRepository jpa;
    private final InvoiceEntityMapper mapper;

    @Override
    @Transactional
    public Invoice save(Invoice invoice) {
        InvoiceEntity changed = mapper.toEntity(invoice);
        InvoiceEntity saved = jpa.findById(changed.getId()).orElseGet(() -> insert(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Invoice> findByIdAndPromoterId(InvoiceId id, PromoterId promoterId) {
        return jpa.findByIdAndPromoterId(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public boolean isRectified(InvoiceId id) {
        return jpa.existsByRectifiedInvoiceId(id.value());
    }

    @Override
    public List<InvoicedIncome> sumByEvents(Collection<EventId> eventIds, PromoterId promoterId) {
        return jpa.sumByEvents(eventIds.stream().map(EventId::value).toList(), promoterId.value());
    }

    @Override
    public PageResult<Invoice> findByEvent(EventId eventId, PromoterId promoterId, PageQuery page) {
        return Pages.toResult(jpa.findByEventIdAndPromoterId(eventId.value(), promoterId.value(), Pages.toPageable(page, NEWEST_FIRST)), page, mapper::toDomain);
    }

    /** Dos rectificativas a la vez de la misma factura: la segunda choca con el índice único. */
    private InvoiceEntity insert(InvoiceEntity created) {
        try {
            return jpa.saveAndFlush(created);
        } catch (DataIntegrityViolationException e) {
            if (created.getRectifiedInvoiceId() != null) throw new InvoiceAlreadyRectifiedException(created.getRectifiedInvoiceNumber());
            throw e;
        }
    }
}
