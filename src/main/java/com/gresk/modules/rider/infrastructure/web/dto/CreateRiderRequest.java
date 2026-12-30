package com.gresk.modules.rider.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateRiderRequest(
        @NotNull UUID artistId,
        @Schema(example = "Rider de la gira") @NotBlank @Size(max = 255) String name) {}
