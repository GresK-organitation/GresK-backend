package com.gresk.modules.finance.infrastructure.web.dto;

import com.gresk.modules.finance.api.WithholdingKind;
import com.gresk.modules.finance.application.command.PayInstallmentCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PayInstallmentRequest(
        @Schema(description = "No puede ser futura") @NotNull LocalDate paidDate,
        @Schema(example = "Transferencia") @NotBlank @Size(max = 50) String paymentMethod,
        @Schema(description = "Sin indicar, no se retiene nada", example = "IRPF_DOMESTIC") WithholdingKind withholdingKind,
        @Schema(description = "Sin indicar, el tipo habitual de esa retención", example = "15")
        @DecimalMin("0") @DecimalMax("100") @Digits(integer = 3, fraction = 2) BigDecimal withholdingRatePercentage,
        @Size(max = 255) String exemptionReason) {

    public PayInstallmentCommand toCommand(UUID installmentId, UUID promoterId) {
        return new PayInstallmentCommand(installmentId, promoterId, paidDate, paymentMethod,
                withholdingKind == null ? WithholdingKind.NONE : withholdingKind, withholdingRatePercentage, exemptionReason);
    }
}
