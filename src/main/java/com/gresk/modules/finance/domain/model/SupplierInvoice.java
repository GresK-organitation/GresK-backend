package com.gresk.modules.finance.domain.model;

import com.gresk.modules.finance.domain.exception.InvalidSupplierInvoiceStatusTransitionException;
import com.gresk.modules.finance.domain.model.valueobject.BudgetDeviation;
import com.gresk.modules.finance.domain.model.valueobject.CostLineId;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceParty;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import lombok.Getter;

import java.time.LocalDate;

/** Una factura recibida, comparada con lo que se había presupuestado. Pasarse del presupuesto avisa, pero no impide registrarla. */
@Getter
public final class SupplierInvoice {

    private final SupplierInvoiceId id;
    private final PromoterId promoterId;
    private final EventId eventId;
    private final CostLineId costLineId;
    private final InvoiceParty supplier;
    /** El que le puso el proveedor. */
    private final String supplierInvoiceNumber;
    /** Sin IVA. */
    private final Money amount;
    private final Money taxAmount;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private final BudgetDeviation deviation;
    private SupplierInvoiceStatus status;
    private String disputeReason;

    private SupplierInvoice(SupplierInvoiceId id, PromoterId promoterId, EventId eventId, CostLineId costLineId, InvoiceParty supplier,
                            String supplierInvoiceNumber, Money amount, Money taxAmount, LocalDate issueDate, LocalDate dueDate, BudgetDeviation deviation,
                            SupplierInvoiceStatus status, String disputeReason) {
        this.id = id;
        this.promoterId = promoterId;
        this.eventId = eventId;
        this.costLineId = costLineId;
        this.supplier = supplier;
        this.supplierInvoiceNumber = supplierInvoiceNumber;
        this.amount = amount;
        this.taxAmount = taxAmount;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.deviation = deviation;
        this.status = status;
        this.disputeReason = disputeReason;
    }

    public static SupplierInvoice register(EventFinancialPlan plan, CostLineId costLineId, InvoiceParty supplier, String supplierInvoiceNumber,
                                           Money amount, Money taxAmount, LocalDate issueDate, LocalDate dueDate) {
        BudgetDeviation deviation = BudgetDeviation.between(plan.costLine(costLineId).budgetedAmount(), amount, plan.getDeviationThresholdPercentage());
        return new SupplierInvoice(SupplierInvoiceId.generate(), plan.getPromoterId(), plan.getEventId(), costLineId, supplier, supplierInvoiceNumber,
                amount, taxAmount, issueDate, dueDate, deviation, SupplierInvoiceStatus.PENDING_REVIEW, null);
    }

    public static SupplierInvoice reconstitute(SupplierInvoiceId id, PromoterId promoterId, EventId eventId, CostLineId costLineId, InvoiceParty supplier,
                                               String supplierInvoiceNumber, Money amount, Money taxAmount, LocalDate issueDate, LocalDate dueDate,
                                               BudgetDeviation deviation, SupplierInvoiceStatus status, String disputeReason) {
        return new SupplierInvoice(id, promoterId, eventId, costLineId, supplier, supplierInvoiceNumber, amount, taxAmount, issueDate, dueDate, deviation,
                status, disputeReason);
    }

    /** Con IVA. */
    public Money total() {
        return amount.add(taxAmount);
    }

    public void validate() {
        if (status != SupplierInvoiceStatus.PENDING_REVIEW) {
            throw new InvalidSupplierInvoiceStatusTransitionException("Solo se puede validar una factura pendiente de revisar.");
        }
        status = SupplierInvoiceStatus.VALIDATED;
    }

    /** @param reason {@code null} si no se explica */
    public void dispute(String reason) {
        if (status == SupplierInvoiceStatus.PAID) {
            throw new InvalidSupplierInvoiceStatusTransitionException("Esta factura ya está pagada y no se puede disputar.");
        }
        status = SupplierInvoiceStatus.DISPUTED;
        disputeReason = reason;
    }

    public void markPaid() {
        if (status != SupplierInvoiceStatus.VALIDATED) {
            throw new InvalidSupplierInvoiceStatusTransitionException("Valida la factura antes de marcarla como pagada.");
        }
        status = SupplierInvoiceStatus.PAID;
    }
}
