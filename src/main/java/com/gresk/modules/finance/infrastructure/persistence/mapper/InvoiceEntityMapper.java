package com.gresk.modules.finance.infrastructure.persistence.mapper;

import com.gresk.modules.finance.domain.model.Invoice;
import com.gresk.modules.finance.domain.model.InvoiceId;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceLine;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceParty;
import com.gresk.modules.finance.domain.model.valueobject.Rectification;
import com.gresk.modules.finance.infrastructure.persistence.entity.InvoiceEntity;
import com.gresk.modules.finance.infrastructure.persistence.entity.InvoiceLineJson;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import org.springframework.stereotype.Component;

@Component
public class InvoiceEntityMapper {

    public Invoice toDomain(InvoiceEntity entity) {
        return Invoice.reconstitute(new InvoiceId(entity.getId()), PromoterId.of(entity.getPromoterId()), new EventId(entity.getEventId()),
                entity.getNumber(),
                new InvoiceParty(entity.getIssuerName(), entity.getIssuerTaxId(), entity.getIssuerAddress(), entity.getIssuerCountry(), entity.getIssuerEmail()),
                new InvoiceParty(entity.getRecipientName(), entity.getRecipientTaxId(), entity.getRecipientAddress(), entity.getRecipientCountry(),
                        entity.getRecipientEmail()),
                entity.getCurrency(), entity.getLines().stream().map(line -> toDomain(line, entity.getCurrency())).toList(), entity.getSubtotal(), entity.getTaxAmount(), entity.getTotal(),
                entity.getIssueDate(), entity.getDueDate(), rectification(entity), entity.getStatus());
    }

    public InvoiceEntity toEntity(Invoice invoice) {
        InvoiceParty issuer = invoice.getIssuer();
        InvoiceParty recipient = invoice.getRecipient();
        InvoiceEntity.InvoiceEntityBuilder entity = InvoiceEntity.builder()
                .id(invoice.getId().value()).promoterId(invoice.getPromoterId().value()).eventId(invoice.getEventId().value()).number(invoice.getNumber())
                .issuerName(issuer.name()).issuerTaxId(issuer.taxId()).issuerAddress(issuer.address()).issuerCountry(issuer.country())
                .issuerEmail(issuer.email())
                .recipientName(recipient.name()).recipientTaxId(recipient.taxId()).recipientAddress(recipient.address())
                .recipientCountry(recipient.country()).recipientEmail(recipient.email())
                .lines(invoice.getLines().stream().map(this::toJson).toList()).subtotal(invoice.getSubtotal()).taxAmount(invoice.getTaxAmount())
                .total(invoice.getTotal()).currency(invoice.getCurrency()).issueDate(invoice.getIssueDate()).dueDate(invoice.getDueDate())
                .status(invoice.getStatus());
        Rectification rectification = invoice.getRectification();
        if (rectification != null) {
            entity.rectifiedInvoiceId(rectification.invoiceId().value()).rectifiedInvoiceNumber(rectification.invoiceNumber())
                    .rectifiedIssueDate(rectification.issueDate()).rectificationReason(rectification.reason());
        }
        return entity.build();
    }

    private Rectification rectification(InvoiceEntity entity) {
        return entity.getRectifiedInvoiceId() == null ? null : new Rectification(new InvoiceId(entity.getRectifiedInvoiceId()),
                entity.getRectifiedInvoiceNumber(), entity.getRectifiedIssueDate(), entity.getRectificationReason());
    }

    private InvoiceLine toDomain(InvoiceLineJson line, String currency) {
        return new InvoiceLine(line.description(), line.quantity(), Money.of(line.unitPrice().amount(), currency),
                line.taxRatePercentage());
    }

    private InvoiceLineJson toJson(InvoiceLine line) {
        return new InvoiceLineJson(line.description(), line.quantity(),
                new InvoiceLineJson.Price(line.unitPrice().amount(), line.unitPrice().currency()), line.taxRatePercentage());
    }
}
