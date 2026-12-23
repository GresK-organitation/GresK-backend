package com.gresk.modules.musicdna.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** La nota de una dimensión, de 0 a 10, y la etiqueta que ve la persona, como «Asiduo» o «Ecléctico». */
public record DimensionScore(BigDecimal score, String label) {

    public DimensionScore {
        Objects.requireNonNull(label, "La etiqueta es obligatoria");
        if (score.signum() < 0 || score.compareTo(BigDecimal.TEN) > 0) {
            throw new IllegalArgumentException("La nota va de 0 a 10: " + score);
        }
    }

    static DimensionScore of(MusicDnaDimension dimension, BigDecimal ratio) {
        BigDecimal score = ratio.divide(dimension.scoreCap(), 10, RoundingMode.HALF_UP).multiply(BigDecimal.TEN)
                .max(BigDecimal.ZERO).min(BigDecimal.TEN).setScale(2, RoundingMode.HALF_UP);
        return new DimensionScore(score, dimension.thresholds().labelFor(ratio));
    }

    static DimensionScore none() {
        return new DimensionScore(BigDecimal.ZERO, "Sin datos");
    }
}
