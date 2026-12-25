package com.gresk.modules.show.infrastructure.web.dto;

import com.gresk.modules.show.domain.model.valueobject.CostCategory;
import com.gresk.modules.show.domain.model.valueobject.CostLineItem;
import com.gresk.modules.show.domain.model.valueobject.CostNature;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CostLineItemRequest(
        @NotNull CostCategory category,
        @Schema(example = "Alquiler de la sala") @NotBlank @Size(max = 255) String label,
        @Schema(description = "El total si es fijo, o lo que cuesta por asistente", example = "2000")
        @NotNull @PositiveOrZero @DecimalMax("9999999999.99") BigDecimal amount,
        @NotNull CostNature nature) {

    CostLineItem toDomain() {
        return new CostLineItem(category, label, amount, nature);
    }
}
