package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.valueobject.RoomAllotment;
import com.gresk.modules.logistics.domain.model.valueobject.RoomType;
import com.gresk.shared.domain.valueobject.Money;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record RoomAllotmentRequest(
        @NotNull RoomType roomType, @PositiveOrZero int quantity,
        @Schema(description = "Por noche", example = "80.50") @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal costAmount,
        @Schema(example = "EUR") @NotNull @Pattern(regexp = "[A-Z]{3}") String currency) {

    public RoomAllotment toAllotment() {
        return new RoomAllotment(roomType, quantity, new Money(costAmount, currency));
    }
}
