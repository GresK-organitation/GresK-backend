package com.gresk.modules.musicdna.infrastructure.web.mapper;

import com.gresk.modules.musicdna.domain.model.AudienceDnaInsight;
import com.gresk.modules.musicdna.domain.model.DimensionScore;
import com.gresk.modules.musicdna.domain.model.MusicDnaDimension;
import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.modules.musicdna.infrastructure.web.dto.AudienceDnaInsightResponse;
import com.gresk.modules.musicdna.infrastructure.web.dto.DimensionScoreResponse;
import com.gresk.modules.musicdna.infrastructure.web.dto.UserMusicDnaResponse;
import org.springframework.stereotype.Component;

@Component
public class MusicDnaWebMapper {

    public UserMusicDnaResponse toResponse(UserMusicDna dna) {
        return new UserMusicDnaResponse(dna.userId().value(), score(dna, MusicDnaDimension.INTENSIDAD),
                score(dna, MusicDnaDimension.DIVERSIDAD), score(dna, MusicDnaDimension.CRITICIDAD), score(dna, MusicDnaDimension.LOCALISMO),
                score(dna, MusicDnaDimension.ANTIGUEDAD), score(dna, MusicDnaDimension.AUTENTICIDAD), dna.summaryPhrase(),
                dna.calculatedAt(), dna.dataSufficiency());
    }

    private static DimensionScoreResponse score(UserMusicDna dna, MusicDnaDimension dimension) {
        DimensionScore score = dna.score(dimension);
        return new DimensionScoreResponse(score.score(), score.label());
    }

    public AudienceDnaInsightResponse toResponse(AudienceDnaInsight insight) {
        return new AudienceDnaInsightResponse(insight.isSufficient(), insight.sampleSize(), insight.averageScores());
    }
}
