package com.gresk.modules.rider.infrastructure.web.dto;

import com.gresk.modules.rider.api.RiderItemCategory;
import com.gresk.modules.rider.domain.model.valueobject.LineItemRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Map;

public record SaveLineItemRequest(
        @NotNull RiderItemCategory category,
        @Schema(example = "Amplificador de bajo") @NotBlank @Size(max = 255) String description,
        @Schema(example = "1") @Min(1) int quantity,
        boolean required,
        @Schema(description = "Detalles libres; el PDF traduce `brand`, `model`, `channels` y `monitorMixes`", example = "{\"brand\":\"Ampeg\"}")
        @Size(max = 30) Map<String, String> attributes,
        @Size(max = 2000) String notes) {

    public LineItemRequest toItem() {
        return new LineItemRequest(category, description, quantity, required, attributes, notes);
    }
}
