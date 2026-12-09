package com.gresk.modules.musicdna.domain.model;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Perfil agregado (B2B) del ADN Musical de los asistentes a un evento.
 * {@code insufficientData} se activa por debajo del umbral de k-anonimato
 * configurado ({@code gresk.musicdna.b2b-min-sample-size}) — nunca se
 * expone un agregado por debajo de ese umbral, para no poder re-identificar
 * a un asistente concreto cruzando filtros.
 */
public record AudienceDnaInsight(int sampleSize, Map<MusicDnaDimension, BigDecimal> averageScores) {

    public static AudienceDnaInsight insufficientData(int sampleSize) {
        return new AudienceDnaInsight(sampleSize, Map.of());
    }

    public boolean isSufficient() {
        return !averageScores.isEmpty();
    }
}
