package com.gresk.modules.finance.infrastructure.persistence.mapper;

import com.gresk.modules.finance.domain.model.SupplierInvoice;
import com.gresk.modules.finance.domain.model.SupplierInvoiceId;
import com.gresk.modules.finance.domain.model.valueobject.BudgetDeviation;
import com.gresk.modules.finance.domain.model.valueobject.CostLineId;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceParty;
import com.gresk.modules.finance.infrastructure.persistence.entity.SupplierInvoiceEntity;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import org.springframework.stereotype.Component;

@Component
public class SupplierInvoiceEntityMapper {

    public SupplierInvoice toDomain(SupplierInvoiceEntity entity) {
        String currency = entity.getCurrency();
        return SupplierInvoice.reconstitute(new SupplierInvoiceId(entity.getId()), PromoterId.of(entity.getPromoterId()), new EventId(entity.getEventId()),
                new CostLineId(entity.getCostLineId()),
                new InvoiceParty(entity.getSupplierName(), entity.getSupplierTaxId(), entity.getSupplierAddress(), entity.getSupplierCountry(),
                        entity.getSupplierEmail()),
                entity.getSupplierInvoiceNumber(), Money.of(entity.getAmount(), currency), Money.of(entity.getTaxAmount(), currency),
                entity.getIssueDate(), entity.getDueDate(),
                new BudgetDeviation(Amounts.toMoney(entity.getBudgetedAmount(), currency), entity.getDeviationPercentage(), entity.isDeviationExceedsThreshold()),
                entity.getStatus(), entity.getDisputeReason());
    }

    public SupplierInvoiceEntity toEntity(SupplierInvoice invoice) {
        InvoiceParty supplier = invoice.getSupplier();
        BudgetDeviation deviation = invoice.getDeviation();
        return SupplierInvoiceEntity.builder()
                .id(invoice.getId().value()).promoterId(invoice.getPromoterId().value()).eventId(invoice.getEventId().value())
                .costLineId(invoice.getCostLineId().value()).supplierName(supplier.name()).supplierTaxId(supplier.taxId())
                .supplierAddress(supplier.address()).supplierCountry(supplier.country()).supplierEmail(supplier.email())
                .supplierInvoiceNumber(invoice.getSupplierInvoiceNumber()).amount(invoice.getAmount().amount())
                .taxAmount(invoice.getTaxAmount().amount()).total(invoice.total().amount()).currency(invoice.getAmount().currency())
                .issueDate(invoice.getIssueDate()).dueDate(invoice.getDueDate()).budgetedAmount(Amounts.toAmount(deviation.budgeted()))
                .deviationPercentage(deviation.percentage()).deviationExceedsThreshold(deviation.exceedsThreshold()).status(invoice.getStatus())
                .disputeReason(invoice.getDisputeReason()).build();
    }
}
