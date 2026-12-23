package com.gresk.modules.musicdna.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DimensionScoreTest {

    @Test
    void rechazaScoreFueraDeRango() {
        assertThrows(IllegalArgumentException.class,
                () -> new DimensionScore(new BigDecimal("10.01"), "x"));
        assertThrows(IllegalArgumentException.class,
                () -> new DimensionScore(new BigDecimal("-0.01"), "x"));
    }

    @Test
    void saturaEnDiezAlAlcanzarElCap() {
        DimensionScore score = DimensionScore.of(MusicDnaDimension.INTENSIDAD, new BigDecimal("3.0"));

        assertEquals(new BigDecimal("10.00"), score.score());
        assertEquals("Obsesivo", score.label());
    }

    @Test
    void saturaEnDiezPorEncimaDelCap() {
        DimensionScore score = DimensionScore.of(MusicDnaDimension.INTENSIDAD, new BigDecimal("100"));

        assertEquals(new BigDecimal("10.00"), score.score());
    }

    @Test
    void normalizaProporcionalmenteAlCap() {
        DimensionScore score = DimensionScore.of(MusicDnaDimension.LOCALISMO, new BigDecimal("0.5"));

        assertEquals(new BigDecimal("5.00"), score.score());
        assertEquals("Local", score.label());
    }

    @Test
    void sinDatos_laNotaEsCero() {
        DimensionScore score = DimensionScore.none();

        assertEquals(BigDecimal.ZERO, score.score());
    }
}
