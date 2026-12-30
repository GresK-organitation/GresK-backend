package com.gresk.modules.musicdna.infrastructure.web.dto;

import com.gresk.modules.musicdna.domain.model.MusicDnaDimension;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.Map;

public record AudienceDnaInsightResponse(
        @Schema(description = "false si hay muy pocos asistentes con ADN musical; entonces no hay medias") boolean sufficientData,
        int sampleSize,
        Map<MusicDnaDimension, BigDecimal> averageScores
) {}
