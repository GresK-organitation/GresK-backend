package com.gresk.modules.finance.infrastructure.persistence.adapter;

import com.gresk.modules.finance.domain.model.InvoiceCounter;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceSeries;
import com.gresk.modules.finance.domain.port.out.InvoiceCounterRepository;
import com.gresk.modules.finance.infrastructure.persistence.entity.InvoiceCounterEntity;
import com.gresk.modules.finance.infrastructure.persistence.repository.InvoiceCounterJpaRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class InvoiceCounterPersistenceAdapter implements InvoiceCounterRepository {

    private final InvoiceCounterJpaRepository jpa;

    @Override
    public InvoiceCounter lock(PromoterId promoterId, InvoiceSeries series, int year) {
        jpa.createIfMissing(promoterId.value(), series.name(), year);
        InvoiceCounterEntity counter = jpa.findByPromoterIdAndSeriesAndYear(promoterId.value(), series, year);
        return new InvoiceCounter(promoterId, series, year, counter.getLastNumber(), counter.getLastIssueDate());
    }

    @Override
    public void save(InvoiceCounter counter) {
        jpa.findByPromoterIdAndSeriesAndYear(counter.getPromoterId().value(), counter.getSeries(), counter.getYear())
                .advance(counter.getLastNumber(), counter.getLastIssueDate());
    }
}
