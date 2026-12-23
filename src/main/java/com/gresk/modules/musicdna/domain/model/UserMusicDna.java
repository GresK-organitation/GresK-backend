package com.gresk.modules.musicdna.domain.model;

import com.gresk.shared.domain.id.UserId;

import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Cómo vive una persona la música en directo, en seis dimensiones. Es una foto: cada cálculo sustituye a la anterior entera.
 *
 * @param scores        una nota por dimensión
 * @param summaryPhrase las etiquetas de las tres dimensiones con más nota
 */
public record UserMusicDna(UserId userId, Map<MusicDnaDimension, DimensionScore> scores, String summaryPhrase, Instant calculatedAt,
                           DnaDataSufficiency dataSufficiency) {

    private static final String NO_DATA_SUMMARY = "Sin datos suficientes";
    private static final int LABELS_IN_SUMMARY = 3;
    private static final Duration FRESH_FOR = Duration.ofDays(30);

    public UserMusicDna {
        Objects.requireNonNull(userId, "El usuario es obligatorio");
        Objects.requireNonNull(summaryPhrase, "La frase resumen es obligatoria");
        Objects.requireNonNull(calculatedAt, "La fecha de cálculo es obligatoria");
        Objects.requireNonNull(dataSufficiency, "La suficiencia de datos es obligatoria");
        if (!scores.keySet().containsAll(EnumSet.allOf(MusicDnaDimension.class))) {
            throw new IllegalArgumentException("Falta la nota de alguna dimensión del ADN musical");
        }
        scores = Collections.unmodifiableMap(new EnumMap<>(scores));
    }

    /** Sin ningún concierto documentado, todas las notas son cero. */
    public static UserMusicDna calculate(UserId userId, MusicDnaSignals signals) {
        boolean empty = signals.totalDocumented() == 0;
        Map<MusicDnaDimension, DimensionScore> scores = new EnumMap<>(MusicDnaDimension.class);
        for (MusicDnaDimension dimension : MusicDnaDimension.values()) {
            scores.put(dimension, empty ? DimensionScore.none() : DimensionScore.of(dimension, MusicDnaFormulas.ratio(dimension, signals)));
        }
        return new UserMusicDna(userId, scores, empty ? NO_DATA_SUMMARY : summaryOf(scores), Instant.now(),
                DnaDataSufficiency.fromTotalDocumented(signals.totalDocumented()));
    }

    private static String summaryOf(Map<MusicDnaDimension, DimensionScore> scores) {
        return scores.values().stream()
                .sorted(Comparator.comparing(DimensionScore::score).reversed())
                .limit(LABELS_IN_SUMMARY)
                .map(DimensionScore::label)
                .collect(Collectors.joining(" · "));
    }

    public DimensionScore score(MusicDnaDimension dimension) {
        return scores.get(dimension);
    }

    /** Si ya toca volver a calcularlo. */
    public boolean isStale(Instant now) {
        return calculatedAt.isBefore(now.minus(FRESH_FOR));
    }

    /** Con menos de tres conciertos las notas no representan a la persona, así que no se comparten. */
    public boolean isShareable() {
        return dataSufficiency != DnaDataSufficiency.INSUFFICIENT;
    }
}
