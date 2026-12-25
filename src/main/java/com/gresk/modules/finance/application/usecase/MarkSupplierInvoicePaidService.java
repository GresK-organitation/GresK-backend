package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.application.port.in.MarkSupplierInvoicePaidUseCase;
import com.gresk.modules.finance.domain.model.SupplierInvoice;
import com.gresk.modules.finance.domain.port.out.SupplierInvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class MarkSupplierInvoicePaidService implements MarkSupplierInvoicePaidUseCase {

    private final FinanceLookup lookup;
    private final SupplierInvoiceRepository supplierInvoices;

    @Override
    public SupplierInvoice execute(UUID invoiceId, UUID promoterId) {
        SupplierInvoice invoice = lookup.supplierInvoice(invoiceId, promoterId);
        invoice.markPaid();
        return supplierInvoices.save(invoice);
    }
}
