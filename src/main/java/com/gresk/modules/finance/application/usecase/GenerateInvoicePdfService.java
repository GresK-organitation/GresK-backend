package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.application.dto.InvoicePdf;
import com.gresk.modules.finance.application.port.in.GenerateInvoicePdfUseCase;
import com.gresk.modules.finance.domain.model.Invoice;
import com.gresk.modules.finance.domain.port.out.InvoicePdfPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GenerateInvoicePdfService implements GenerateInvoicePdfUseCase {

    private final FinanceLookup lookup;
    private final InvoicePdfPort pdf;

    @Override
    public InvoicePdf execute(UUID invoiceId, UUID promoterId) {
        Invoice invoice = lookup.invoice(invoiceId, promoterId);
        return new InvoicePdf(invoice.getNumber(), pdf.render(invoice));
    }
}
