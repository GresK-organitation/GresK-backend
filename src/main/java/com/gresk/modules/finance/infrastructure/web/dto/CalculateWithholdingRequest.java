package com.gresk.modules.finance.infrastructure.web.dto;

import com.gresk.modules.finance.api.WithholdingKind;
import com.gresk.modules.finance.application.query.CalculateWithholdingQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CalculateWithholdingRequest(
        @Schema(example = "1000.00") @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal taxBaseAmount,
        @Schema(description = "Sin indicar, euros", example = "EUR")
        @Pattern(regexp = "[A-Z]{3}", message = "tiene que ser un código de moneda como EUR") String currency,
        @Schema(example = "IRPF_DOMESTIC") @NotNull WithholdingKind withholdingKind,
        @Schema(description = "Sin indicar, el tipo habitual de esa retención", example = "7")
        @DecimalMin("0") @DecimalMax("100") @Digits(integer = 3, fraction = 2) BigDecimal ratePercentageOverride,
        @Size(max = 255) String exemptionReason) {

    public CalculateWithholdingQuery toQuery() {
        return new CalculateWithholdingQuery(taxBaseAmount, currency, withholdingKind, ratePercentageOverride, exemptionReason);
    }
}
