package com.gresk.modules.quotation.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AssignSupplierRequest(@NotNull UUID supplierId, @NotNull UUID catalogItemId) {}
