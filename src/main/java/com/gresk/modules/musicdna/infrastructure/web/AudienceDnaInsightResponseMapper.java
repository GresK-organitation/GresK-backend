package com.gresk.modules.musicdna.infrastructure.web;

import com.gresk.modules.musicdna.domain.model.AudienceDnaInsight;
import com.gresk.modules.musicdna.domain.model.MusicDnaDimension;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class AudienceDnaInsightResponseMapper {

    public AudienceDnaInsightResponse toResponse(AudienceDnaInsight insight) {
        Map<String, BigDecimal> averages = insight.averageScores().entrySet().stream()
                .collect(Collectors.toMap(e -> e.getKey().name(), Map.Entry::getValue));
        return new AudienceDnaInsightResponse(insight.isSufficient(), insight.sampleSize(), averages);
    }
}
