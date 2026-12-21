package com.gresk.modules.expense.domain.model;

import com.gresk.modules.finance.domain.model.valueobject.CostSubcategory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Fila guardada de {@code production_expenses}. Con {@code contractId} solo importan IVA, retención,
 * IBAN y nota: los importes del artista salen de su contrato (ver {@link ContractFee}).
 */
public record ExpenseRecord(
        UUID id, UUID promoterId, UUID showId, UUID contractId,
        CostSubcategory category, String beneficiary, String concept,
        BigDecimal budgetAmount, BigDecimal budgetPercentage, BigDecimal actualAmount,
        BigDecimal vatRate, BigDecimal withholdingRate,
        LocalDate dueDate, ExpenseStatus status, String note, String invoiceNumber, String iban,
        String documentKey, String documentName, UUID emailAttachmentId,
        LocalDate paidDate, String paymentMethod) {

    public ExpenseRecord withStatus(ExpenseStatus next, LocalDate paidOn, String method) {
        return new ExpenseRecord(id, promoterId, showId, contractId, category, beneficiary, concept, budgetAmount,
                budgetPercentage, actualAmount, vatRate, withholdingRate, dueDate, next, note, invoiceNumber, iban,
                documentKey, documentName, emailAttachmentId, paidOn, method);
    }

    public ExpenseRecord withDocument(String key, String name) {
        return new ExpenseRecord(id, promoterId, showId, contractId, category, beneficiary, concept, budgetAmount,
                budgetPercentage, actualAmount, vatRate, withholdingRate, dueDate, status, note, invoiceNumber, iban,
                key, name, null, paidDate, paymentMethod);
    }
}
