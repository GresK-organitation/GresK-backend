package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.application.port.in.MarkInvoicePaidUseCase;
import com.gresk.modules.finance.domain.model.Invoice;
import com.gresk.modules.finance.domain.port.out.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class MarkInvoicePaidService implements MarkInvoicePaidUseCase {

    private final FinanceLookup lookup;
    private final InvoiceRepository invoices;

    @Override
    public Invoice execute(UUID invoiceId, UUID promoterId) {
        Invoice invoice = lookup.invoice(invoiceId, promoterId);
        invoice.markPaid();
        return invoices.save(invoice);
    }
}
