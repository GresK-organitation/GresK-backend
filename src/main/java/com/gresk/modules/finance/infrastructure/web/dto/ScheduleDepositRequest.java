package com.gresk.modules.finance.infrastructure.web.dto;

import com.gresk.modules.finance.application.command.ScheduleDepositCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ScheduleDepositRequest(
        @NotNull UUID linkedContractId,
        @Schema(description = "Antes de retenciones", example = "500.00") @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal amount,
        @Schema(description = "Sin indicar, la del contrato. Ninguna otra vale", example = "EUR")
        @Pattern(regexp = "[A-Z]{3}", message = "tiene que ser un código de moneda como EUR") String currency,
        @NotNull LocalDate dueDate,
        @Schema(example = "50 % a la firma") @Size(max = 500) String description) {

    public ScheduleDepositCommand toCommand(UUID promoterId) {
        return new ScheduleDepositCommand(promoterId, linkedContractId, amount, currency, dueDate, description);
    }
}
