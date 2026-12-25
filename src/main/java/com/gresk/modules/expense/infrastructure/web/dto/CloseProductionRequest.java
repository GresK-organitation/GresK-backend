package com.gresk.modules.expense.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

public record CloseProductionRequest(@Schema(example = "120") int attendance, @Schema(description = "Sin IVA", example = "2400") BigDecimal revenue) {}
