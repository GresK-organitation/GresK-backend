package com.gresk.modules.rider.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateRiderFromTemplateRequest(
        @Schema(description = "`rock-band`, `dj-set` o `acoustic-duo`; con otra, el rider empieza en blanco", example = "rock-band")
        @NotBlank String template,
        @NotNull UUID artistId,
        @Schema(example = "Rider de la gira") @NotBlank @Size(max = 255) String name) {}
