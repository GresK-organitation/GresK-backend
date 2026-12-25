package com.gresk.modules.passport.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RevokeStampRequest(@Schema(example = "FRAUD") @NotBlank @Size(max = 50) String reasonCode,
                                 @Schema(example = "Entrada duplicada") @Size(max = 500) String detail) {}
