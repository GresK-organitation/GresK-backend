package com.gresk.modules.musicdna.infrastructure.web;

import java.math.BigDecimal;
import java.util.Map;

public record AudienceDnaInsightResponse(
        boolean sufficientData,
        int sampleSize,
        Map<String, BigDecimal> averageScores
) {}
