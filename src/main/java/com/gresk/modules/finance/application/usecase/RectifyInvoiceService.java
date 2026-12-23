package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.application.port.in.RectifyInvoiceUseCase;
import com.gresk.modules.finance.domain.exception.InvoiceAlreadyRectifiedException;
import com.gresk.modules.finance.domain.model.Invoice;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceNumber;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceParty;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceSeries;
import com.gresk.modules.finance.domain.port.out.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class RectifyInvoiceService implements RectifyInvoiceUseCase {

    private final FinanceLookup lookup;
    private final InvoiceRepository invoices;
    private final InvoiceIssuing issuing;

    @Override
    public Invoice execute(UUID invoiceId, UUID promoterId, String reason) {
        Invoice original = lookup.invoice(invoiceId, promoterId);
        original.requireRectifiable();
        if (invoices.isRectified(original.getId())) throw new InvoiceAlreadyRectifiedException(original.getNumber());
        LocalDate today = FinanceCalendar.today();
        InvoiceParty issuer = issuing.issuer(promoterId);
        InvoiceNumber number = issuing.nextNumber(original.getPromoterId(), InvoiceSeries.RECTIFYING, today);
        Invoice rectifying = original.rectify(number, issuer, today, reason);
        invoices.save(original);
        return invoices.save(rectifying);
    }
}
