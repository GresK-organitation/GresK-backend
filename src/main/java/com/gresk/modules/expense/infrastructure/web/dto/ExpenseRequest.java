package com.gresk.modules.expense.infrastructure.web.dto;

import com.gresk.modules.expense.application.command.ExpenseCommand;
import com.gresk.modules.finance.api.CostSubcategory;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** Un gasto. Los datos los comprueba el dominio, que explica a la promotora qué falta ({@code INVALID_EXPENSE} o {@code INVALID_IBAN}). */
public record ExpenseRequest(
        CostSubcategory category,
        @Schema(description = "A quién hay que pagar. Hasta 255 caracteres", example = "Sala Uno") String beneficiary,
        @Schema(description = "Hasta 500 caracteres") String concept,
        @Schema(description = "Lo previsto, sin IVA", example = "1000") BigDecimal budgetAmount,
        @Schema(description = "Lo previsto como % de la taquilla sin IVA (la comisión de venta, con IVA). No cuenta si hay `budgetAmount`", example = "10") BigDecimal budgetPercentage,
        @Schema(description = "El importe de la factura, sin IVA. Sin indicar, aún no ha llegado", example = "1200") BigDecimal actualAmount,
        @Schema(description = "En %", example = "21") BigDecimal vatRate,
        @Schema(description = "En %", example = "19") BigDecimal withholdingRate,
        LocalDate dueDate,
        @Schema(description = "Hasta 500 caracteres") String note,
        @Schema(description = "Hasta 100 caracteres") String invoiceNumber,
        @Schema(example = "ES91 2100 0418 4502 0005 1332") String iban,
        @Schema(description = "Un fichero recibido en un correo de esta producción, como factura") UUID emailAttachmentId,
        @Schema(description = "Para apuntarla aunque ya haya otra con ese número del mismo beneficiario") boolean confirmDuplicate) {

    public ExpenseCommand toCommand() {
        return new ExpenseCommand(category, beneficiary, concept, budgetAmount, budgetPercentage, actualAmount, vatRate, withholdingRate, dueDate, note,
                invoiceNumber, iban, emailAttachmentId, confirmDuplicate);
    }
}
