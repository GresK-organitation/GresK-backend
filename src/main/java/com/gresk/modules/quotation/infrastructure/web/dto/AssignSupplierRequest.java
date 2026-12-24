package com.gresk.modules.quotation.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

@Schema(example = """
        {"supplierId": "3fa85f64-5717-4562-b3fc-2c963f66afa6", "catalogItemId": "7c9e6679-7425-40de-944b-e07fc1f90ae7"}""")
public record AssignSupplierRequest(@NotNull UUID supplierId, @NotNull UUID catalogItemId) {}
