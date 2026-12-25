package com.gresk.modules.finance.infrastructure.web.dto;

import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.modules.finance.application.command.CostLineCommand;
import com.gresk.modules.finance.domain.model.valueobject.CostType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CostLineRequest(
        @Schema(example = "FIXED") @NotNull CostType category,
        @Schema(example = "VENUE_RENTAL") @NotNull CostSubcategory subcategory,
        @Schema(example = "Alquiler de la sala") @Size(max = 500) String description,
        @Schema(description = "Sin IVA. Obligatorio en los costes fijos", example = "1200.00")
        @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal budgetedAmount,
        @Schema(description = "Sobre la taquilla bruta, de 0 a 100. Solo en los costes variables")
        @DecimalMin("0") @DecimalMax("100") @Digits(integer = 3, fraction = 2) BigDecimal variablePercentage,
        @Schema(description = "Sin indicar, la del concierto. Ninguna otra vale", example = "EUR")
        @Pattern(regexp = "[A-Z]{3}", message = "tiene que ser un código de moneda como EUR") String currency) {

    public CostLineCommand toCommand() {
        return new CostLineCommand(category, subcategory, description, budgetedAmount, variablePercentage, currency);
    }
}
