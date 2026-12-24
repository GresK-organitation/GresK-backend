package com.gresk.modules.booking.infrastructure.web.dto;

import com.gresk.modules.booking.domain.model.BookingStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

@Schema(example = """
        {"targetStatus": "CONFIRMED"}""")
public record PromoteHoldRequest(
        @Schema(description = "`HOLD_2` o `CONFIRMED`") @NotNull BookingStatus targetStatus,
        @Schema(description = "Obligatoria para pasar a `HOLD_2`") Instant newHoldExpiresAt) {}
