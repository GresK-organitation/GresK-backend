package com.gresk.modules.musicdna.infrastructure.web.dto;

import com.gresk.modules.musicdna.domain.model.DnaDataSufficiency;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

public record UserMusicDnaResponse(
        UUID userId,
        DimensionScoreResponse intensidad,
        DimensionScoreResponse diversidad,
        DimensionScoreResponse criticidad,
        DimensionScoreResponse localismo,
        DimensionScoreResponse antiguedad,
        DimensionScoreResponse autenticidad,
        @Schema(example = "Asiduo · Ecléctico · Arraigado") String summaryPhrase,
        Instant calculatedAt,
        DnaDataSufficiency dataSufficiency
) {}
