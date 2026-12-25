package com.gresk.modules.show.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

public record CancelShowRequest(@Schema(example = "El recinto cierra por obras") @Size(max = 2000) String reason) {}
