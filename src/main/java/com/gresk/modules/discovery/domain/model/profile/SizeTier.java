package com.gresk.modules.discovery.domain.model.profile;

/**
 * Clasificación del tamaño de un artista según la popularidad de Spotify
 * (0-100, aproximación más cercana a oyentes mensuales que expone la API
 * gratuita de Spotify). Cuanto más pequeño, más interesante para el
 * descubrimiento — es un filtro positivo, no un obstáculo.
 */
public enum SizeTier {
    NO_SPOTIFY,   // sin vínculo a Spotify: solo catálogo GresK
    MICRO,        // popularity < 15  (~< 1K oyentes/mes)
    SMALL,        // popularity 15-30 (1K-10K)
    EMERGING,     // popularity 30-45 (10K-100K)
    GROWING,      // popularity 45-60 (100K-500K)
    ESTABLISHED;  // popularity > 60

    /** Convierte el valor de texto tal y como llega de una fila de SQL nativo (columna sizeTier). */
    public static SizeTier fromDbValue(String value) {
        return SizeTier.valueOf(value);
    }

    public static SizeTier fromPopularity(Integer popularity) {
        if (popularity == null) return NO_SPOTIFY;
        if (popularity < 15) return MICRO;
        if (popularity < 30) return SMALL;
        if (popularity < 45) return EMERGING;
        if (popularity < 60) return GROWING;
        return ESTABLISHED;
    }

    /** Nivel de profundidad de "El Descenso": 0 Superficie, 1 En ascenso, 2 Emergentes, 3 Subsuelo. */
    public int depthLevel() {
        return switch (this) {
            case ESTABLISHED -> 0;
            case GROWING -> 1;
            case EMERGING -> 2;
            case SMALL, MICRO, NO_SPOTIFY -> 3;
        };
    }

    /** El voto de demanda solo tiene sentido para artistas que todavía no han llegado — no para los ya consolidados. */
    public boolean isDemandVoteEligible() {
        return this != ESTABLISHED;
    }
}
