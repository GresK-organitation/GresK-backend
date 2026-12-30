package com.gresk.modules.show.infrastructure.web.dto;

import com.gresk.modules.show.application.command.SettleShowCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.UUID;

public record SettleShowRequest(
        @Schema(example = "320") @Min(0) int actualAttendance,
        @Schema(example = "6400.50") @NotNull @PositiveOrZero @DecimalMax("9999999999.99") BigDecimal actualRevenue,
        @Schema(example = "3000") @NotNull @PositiveOrZero @DecimalMax("9999999999.99") BigDecimal actualCosts) {

    public SettleShowCommand toCommand(UUID showId, UUID promoterId) {
        return new SettleShowCommand(showId, promoterId, actualAttendance, actualRevenue, actualCosts);
    }
}
