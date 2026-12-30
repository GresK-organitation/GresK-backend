package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.api.InvoicedIncome;
import com.gresk.modules.finance.api.InvoicedIncomeApi;
import com.gresk.modules.finance.domain.port.out.InvoiceRepository;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class InvoicedIncomeService implements InvoicedIncomeApi {

    private final InvoiceRepository invoices;

    @Override
    public List<InvoicedIncome> findByEvents(Collection<UUID> eventIds, UUID promoterId) {
        return eventIds.isEmpty() ? List.of() : invoices.sumByEvents(eventIds.stream().map(EventId::new).toList(), PromoterId.of(promoterId));
    }
}
