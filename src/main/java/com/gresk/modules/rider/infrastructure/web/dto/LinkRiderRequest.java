package com.gresk.modules.rider.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

@Schema(example = """
        {"riderId": "3fa85f64-5717-4562-b3fc-2c963f66afa6"}""")
public record LinkRiderRequest(@NotNull UUID riderId) {}
