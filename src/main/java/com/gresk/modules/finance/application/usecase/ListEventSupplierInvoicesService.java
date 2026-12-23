package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.application.port.in.ListEventSupplierInvoicesUseCase;
import com.gresk.modules.finance.domain.model.SupplierInvoice;
import com.gresk.modules.finance.domain.port.out.SupplierInvoiceRepository;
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
public class ListEventSupplierInvoicesService implements ListEventSupplierInvoicesUseCase {

    private final SupplierInvoiceRepository supplierInvoices;

    @Override
    public PageResult<SupplierInvoice> execute(UUID eventId, UUID promoterId, PageQuery page) {
        return supplierInvoices.findByEvent(new EventId(eventId), PromoterId.of(promoterId), page);
    }
}
