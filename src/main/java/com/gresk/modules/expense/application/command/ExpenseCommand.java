package com.gresk.modules.expense.application.command;

import com.gresk.modules.expense.domain.model.valueobject.ExpenseDetails;
import com.gresk.modules.finance.api.CostSubcategory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Los datos de un gasto. En el caché de un artista solo cuentan el IVA, la retención, el IBAN y la nota.
 *
 * @param emailAttachmentId un fichero recibido en un correo de la producción, como factura; {@code null} para dejar la que haya
 * @param confirmDuplicate  si ya sabe que hay otra factura con ese número del mismo beneficiario
 */
public record ExpenseCommand(CostSubcategory category, String beneficiary, String concept, BigDecimal budgetAmount, BigDecimal budgetPercentage,
                             BigDecimal actualAmount, BigDecimal vatRate, BigDecimal withholdingRate, LocalDate dueDate, String note,
                             String invoiceNumber, String iban, UUID emailAttachmentId, boolean confirmDuplicate) {

    public ExpenseDetails details() {
        return ExpenseDetails.of(category, beneficiary, concept, budgetAmount, budgetPercentage, actualAmount, vatRate, withholdingRate, dueDate, note,
                invoiceNumber, iban);
    }
}
