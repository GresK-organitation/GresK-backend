package com.gresk.modules.musicdna.infrastructure.persistence.mapper;

import com.gresk.modules.musicdna.domain.model.DimensionScore;
import com.gresk.modules.musicdna.domain.model.MusicDnaDimension;
import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.modules.musicdna.infrastructure.persistence.entity.MusicDnaSnapshot;
import com.gresk.shared.domain.id.UserId;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class UserMusicDnaEntityMapper {

    public MusicDnaSnapshot toSnapshot(UserMusicDna dna) {
        DimensionScore intensidad = dna.score(MusicDnaDimension.INTENSIDAD);
        DimensionScore diversidad = dna.score(MusicDnaDimension.DIVERSIDAD);
        DimensionScore criticidad = dna.score(MusicDnaDimension.CRITICIDAD);
        DimensionScore localismo = dna.score(MusicDnaDimension.LOCALISMO);
        DimensionScore antiguedad = dna.score(MusicDnaDimension.ANTIGUEDAD);
        DimensionScore autenticidad = dna.score(MusicDnaDimension.AUTENTICIDAD);
        return MusicDnaSnapshot.builder()
                .intensidadScore(intensidad.score()).intensidadLabel(intensidad.label())
                .diversidadScore(diversidad.score()).diversidadLabel(diversidad.label())
                .criticidadScore(criticidad.score()).criticidadLabel(criticidad.label())
                .localismoScore(localismo.score()).localismoLabel(localismo.label())
                .antiguedadScore(antiguedad.score()).antiguedadLabel(antiguedad.label())
                .autenticidadScore(autenticidad.score()).autenticidadLabel(autenticidad.label())
                .summaryPhrase(dna.summaryPhrase())
                .calculatedAt(dna.calculatedAt())
                .dataSufficiency(dna.dataSufficiency())
                .build();
    }

    public UserMusicDna toDomain(UUID userId, MusicDnaSnapshot row) {
        Map<MusicDnaDimension, DimensionScore> scores = Map.of(
                MusicDnaDimension.INTENSIDAD, new DimensionScore(row.getIntensidadScore(), row.getIntensidadLabel()),
                MusicDnaDimension.DIVERSIDAD, new DimensionScore(row.getDiversidadScore(), row.getDiversidadLabel()),
                MusicDnaDimension.CRITICIDAD, new DimensionScore(row.getCriticidadScore(), row.getCriticidadLabel()),
                MusicDnaDimension.LOCALISMO, new DimensionScore(row.getLocalismoScore(), row.getLocalismoLabel()),
                MusicDnaDimension.ANTIGUEDAD, new DimensionScore(row.getAntiguedadScore(), row.getAntiguedadLabel()),
                MusicDnaDimension.AUTENTICIDAD, new DimensionScore(row.getAutenticidadScore(), row.getAutenticidadLabel()));
        return new UserMusicDna(UserId.of(userId), scores, row.getSummaryPhrase(), row.getCalculatedAt(), row.getDataSufficiency());
    }
}
