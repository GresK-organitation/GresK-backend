package com.gresk.modules.musicdna.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Promedia, por dimensión, el ADN Musical de un grupo de usuarios (el
 * público de un evento). Puro y sin dependencias — igual que
 * {@link MusicDnaFormulas} — para poder testearlo sin mocks.
 */
public final class AudienceDnaAggregator {

    private AudienceDnaAggregator() {}

    public static Map<MusicDnaDimension, BigDecimal> average(List<UserMusicDna> profiles) {
        Map<MusicDnaDimension, BigDecimal> result = new EnumMap<>(MusicDnaDimension.class);
        result.put(MusicDnaDimension.INTENSIDAD,   averageOf(profiles, UserMusicDna::getIntensidad));
        result.put(MusicDnaDimension.DIVERSIDAD,   averageOf(profiles, UserMusicDna::getDiversidad));
        result.put(MusicDnaDimension.CRITICIDAD,   averageOf(profiles, UserMusicDna::getCriticidad));
        result.put(MusicDnaDimension.LOCALISMO,    averageOf(profiles, UserMusicDna::getLocalismo));
        result.put(MusicDnaDimension.ANTIGUEDAD,   averageOf(profiles, UserMusicDna::getAntiguedad));
        result.put(MusicDnaDimension.AUTENTICIDAD, averageOf(profiles, UserMusicDna::getAutenticidad));
        return result;
    }

    private static BigDecimal averageOf(List<UserMusicDna> profiles, Function<UserMusicDna, DimensionScore> extractor) {
        if (profiles.isEmpty()) return BigDecimal.ZERO;
        BigDecimal sum = profiles.stream()
                .map(extractor)
                .map(DimensionScore::score)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(profiles.size()), 2, RoundingMode.HALF_UP);
    }
}
