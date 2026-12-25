package com.gresk.modules.musicdna.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * El ADN musical medio del público de un concierto. Con muy poca gente no hay medias, para que no se pueda deducir la de
 * nadie en concreto.
 *
 * @param sampleSize    personas que se han podido tener en cuenta
 * @param averageScores nota media de cada dimensión; vacío si no hay bastante gente
 */
public record AudienceDnaInsight(int sampleSize, Map<MusicDnaDimension, BigDecimal> averageScores) {

    /** @param minSampleSize a partir de cuántas personas se dan las medias */
    public static AudienceDnaInsight of(List<UserMusicDna> audience, int minSampleSize) {
        if (audience.isEmpty() || audience.size() < minSampleSize) return new AudienceDnaInsight(audience.size(), Map.of());
        Map<MusicDnaDimension, BigDecimal> averages = new EnumMap<>(MusicDnaDimension.class);
        for (MusicDnaDimension dimension : MusicDnaDimension.values()) {
            BigDecimal sum = audience.stream().map(dna -> dna.score(dimension).score()).reduce(BigDecimal.ZERO, BigDecimal::add);
            averages.put(dimension, sum.divide(BigDecimal.valueOf(audience.size()), 2, RoundingMode.HALF_UP));
        }
        return new AudienceDnaInsight(audience.size(), averages);
    }

    public boolean isSufficient() {
        return !averageScores.isEmpty();
    }
}
