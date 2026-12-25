package com.gresk.modules.contract.infrastructure.web.dto;

import com.gresk.modules.contract.domain.model.valueobject.WithholdingTax;
import com.gresk.modules.contract.domain.model.valueobject.WithholdingTaxType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** La retención del caché. Los importes los calcula quien redacta el contrato. */
public record WithholdingTaxDto(
        WithholdingTaxType type,
        @Schema(example = "15") @DecimalMin("0") @DecimalMax("100") BigDecimal ratePercentage,
        @DecimalMin("0") @DecimalMax("9999999999.99") BigDecimal taxBase,
        @DecimalMin("0") @DecimalMax("9999999999.99") BigDecimal withheldAmount,
        @Size(max = 255) String exemptionReason) {

    /** {@code null} si no se ha indicado. */
    public static WithholdingTaxDto of(WithholdingTax tax) {
        return tax == null ? null
                : new WithholdingTaxDto(tax.type(), tax.ratePercentage(), tax.taxBase(), tax.withheldAmount(), tax.exemptionReason());
    }

    public WithholdingTax toWithholdingTax() {
        return new WithholdingTax(type, ratePercentage, taxBase, withheldAmount, exemptionReason);
    }
}
