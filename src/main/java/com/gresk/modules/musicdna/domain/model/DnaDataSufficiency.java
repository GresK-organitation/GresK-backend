package com.gresk.modules.musicdna.domain.model;

/**
 * Cuánto fiarse de un {@link UserMusicDna}: con pocos eventos documentados
 * los ratios de {@link MusicDnaFormulas} son ruido estadístico, no señal.
 * Puerta de entrada para todo lo que se muestre/exporte fuera del propio
 * perfil (carta compartible, comparativas) — nunca se expone/exporta un
 * ADN {@code INSUFFICIENT} como si fuera representativo.
 */
public enum DnaDataSufficiency {
    INSUFFICIENT,
    EMERGING,
    ESTABLISHED;

    public static DnaDataSufficiency fromTotalDocumented(long totalDocumented) {
        if (totalDocumented >= 10) return ESTABLISHED;
        if (totalDocumented >= 3) return EMERGING;
        return INSUFFICIENT;
    }
}
