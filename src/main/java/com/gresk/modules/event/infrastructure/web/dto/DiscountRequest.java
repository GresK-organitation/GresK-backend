package com.gresk.modules.event.infrastructure.web.dto;

import com.gresk.modules.event.application.command.SetDiscountCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record DiscountRequest(
        @NotNull @Positive @Schema(description = "Precio rebajado", example = "12.50") BigDecimal price,
        @Min(1) @Schema(description = "Horas antes del evento en que empieza; sin valor, ya o al abrir la venta") Integer startsHoursBefore,
        @Min(1) @Schema(description = "Cuántas horas dura; sin valor, hasta que se quite") Integer durationHours) {

    public SetDiscountCommand toCommand(UUID eventId, UUID promoterId) {
        return new SetDiscountCommand(eventId, promoterId, price, startsHoursBefore, durationHours);
    }
}
