package com.gresk.modules.finance.infrastructure.web.dto;

import com.gresk.modules.finance.application.command.CorrectSettlementCommand;
import com.gresk.modules.finance.domain.model.valueobject.PercentageBase;
import com.gresk.modules.finance.domain.model.valueobject.SettlementDealType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.UUID;

/** Cada tipo de acuerdo lleva unos datos y no admite los demás: lo comprueba el dominio. */
public record CorrectSettlementRequest(
        @Schema(example = "VERSUS") @NotNull SettlementDealType dealType,
        @Schema(description = "En todos menos `DOOR_SPLIT`", example = "2000.00") @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal guaranteedAmount,
        @Schema(description = "En todos menos `FLAT_FEE`, de 0 a 100", example = "70")
        @DecimalMin("0") @DecimalMax("100") @Digits(integer = 3, fraction = 2) BigDecimal artistPercentage,
        @Schema(description = "Solo en `GUARANTEED_MIN_PLUS_PERCENTAGE`") @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal revenueThreshold,
        @Schema(description = "Sobre qué va el porcentaje. Sin indicar, la taquilla sin IVA ni comisión de venta", example = "NET_BOX_OFFICE")
        PercentageBase percentageBase,
        @Schema(description = "Lo que cobra quien vende las entradas, sin IVA. Sin indicar, la apuntada en los gastos", example = "300.00")
        @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal ticketingCommission) {

    public CorrectSettlementCommand toCommand(UUID settlementId, UUID promoterId) {
        return new CorrectSettlementCommand(promoterId, settlementId, dealType, guaranteedAmount, artistPercentage, revenueThreshold, percentageBase,
                ticketingCommission);
    }
}
