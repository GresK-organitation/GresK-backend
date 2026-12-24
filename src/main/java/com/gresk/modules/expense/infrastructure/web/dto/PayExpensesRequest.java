package com.gresk.modules.expense.infrastructure.web.dto;

import com.gresk.modules.expense.application.command.PayExpensesCommand;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record PayExpensesRequest(
        List<UUID> ids,
        @Schema(description = "No puede ser futura. Sin indicar, hoy") LocalDate paidDate,
        @Schema(description = "Sin indicar, transferencia, que necesita el IBAN", example = "Efectivo") String method) {

    public PayExpensesCommand toCommand() {
        return new PayExpensesCommand(ids, paidDate, method);
    }
}
