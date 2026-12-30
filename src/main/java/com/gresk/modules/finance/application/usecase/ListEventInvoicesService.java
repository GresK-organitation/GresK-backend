package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.application.port.in.ListEventInvoicesUseCase;
import com.gresk.modules.finance.domain.model.Invoice;
import com.gresk.modules.finance.domain.port.out.InvoiceRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListEventInvoicesService implements ListEventInvoicesUseCase {

    private final InvoiceRepository invoices;

    @Override
    public PageResult<Invoice> execute(UUID eventId, UUID promoterId, PageQuery page) {
        return invoices.findByEvent(new EventId(eventId), PromoterId.of(promoterId), page);
    }
}
