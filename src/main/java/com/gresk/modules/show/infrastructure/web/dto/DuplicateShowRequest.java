package com.gresk.modules.show.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DuplicateShowRequest(@Schema(example = "Residencia, segunda noche") @NotBlank @Size(max = 255) String name) {}
