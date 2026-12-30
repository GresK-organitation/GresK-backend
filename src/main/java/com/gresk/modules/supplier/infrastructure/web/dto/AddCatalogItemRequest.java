package com.gresk.modules.supplier.infrastructure.web.dto;

import com.gresk.modules.supplier.api.SupplierCategory;
import com.gresk.modules.supplier.domain.model.valueobject.CatalogItemDetails;
import com.gresk.modules.supplier.domain.model.valueobject.PricingUnit;
import com.gresk.shared.domain.valueobject.Money;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record AddCatalogItemRequest(
        @Schema(example = "SOUND") @NotNull SupplierCategory category,
        @Schema(example = "PA 5 kW con técnico") @NotBlank @Size(max = 255) String itemName,
        @Schema(example = "350.50") @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal unitPriceAmount,
        @Schema(example = "EUR") @NotNull @Pattern(regexp = "[A-Z]{3}", message = "tiene que ser un código de moneda como EUR") String unitPriceCurrency,
        @Schema(example = "PER_DAY") @NotNull PricingUnit pricingUnit,
        @Schema(description = "Días de antelación con los que hay que pedirlo", example = "3") @PositiveOrZero Integer leadTimeDays,
        @Size(max = 2000) String notes) {

    public CatalogItemDetails details() {
        return new CatalogItemDetails(category, itemName, Money.of(unitPriceAmount, unitPriceCurrency), pricingUnit, leadTimeDays, notes);
    }
}
