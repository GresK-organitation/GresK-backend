package com.gresk.modules.booking.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record RescheduleBookingRequest(
        @NotNull Instant newEventDate,
        @Schema(description = "Se añade a las notas") @Size(max = 2000) String reason) {}
