package com.gresk.modules.finance.infrastructure.web.mapper;

import com.gresk.modules.finance.domain.model.Invoice;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceParty;
import com.gresk.modules.finance.domain.model.valueobject.Rectification;
import com.gresk.modules.finance.infrastructure.web.dto.InvoiceResponse;
import com.gresk.modules.finance.infrastructure.web.dto.PartyResponse;
import org.springframework.stereotype.Component;

@Component
public class InvoiceWebMapper {

    public InvoiceResponse toResponse(Invoice invoice) {
        Rectification rectification = invoice.getRectification();
        return new InvoiceResponse(invoice.getId().value(), invoice.getEventId().value(), invoice.getNumber(), toResponse(invoice.getIssuer()),
                toResponse(invoice.getRecipient()),
                invoice.getLines().stream().map(line -> new InvoiceResponse.Line(line.description(), line.quantity(), line.unitPrice().amount(),
                        line.taxRatePercentage(), line.total())).toList(),
                invoice.taxes().stream().map(tax -> new InvoiceResponse.Tax(tax.ratePercentage(), tax.base(), tax.amount())).toList(),
                invoice.getSubtotal(), invoice.getTaxAmount(), invoice.getTotal(), invoice.getCurrency(), invoice.getStatus(), invoice.getIssueDate(),
                invoice.getDueDate(), rectification == null ? null : new InvoiceResponse.RectificationResponse(rectification.invoiceId().value(),
                        rectification.invoiceNumber(), rectification.reason()));
    }

    private static PartyResponse toResponse(InvoiceParty party) {
        return new PartyResponse(party.name(), party.taxId(), party.address(), party.country(), party.email());
    }
}
