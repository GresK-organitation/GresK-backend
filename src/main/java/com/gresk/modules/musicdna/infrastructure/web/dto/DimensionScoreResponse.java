package com.gresk.modules.musicdna.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

public record DimensionScoreResponse(@Schema(description = "De 0 a 10") BigDecimal score, @Schema(example = "Asiduo") String label) {}
