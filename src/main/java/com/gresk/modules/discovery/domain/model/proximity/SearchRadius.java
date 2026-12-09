package com.gresk.modules.discovery.domain.model.proximity;

/** Radio de búsqueda del radar de proximidad, en metros. Acotado para evitar radios absurdos (todo el país). */
public record SearchRadius(int meters) {

    private static final int MIN_METERS = 200;
    private static final int MAX_METERS = 10_000;
    private static final int MAX_WIDEN_METERS = 15_000;

    /** Grados de margen del bounding box por metro de radio, sobrestimado para no descartar resultados válidos. */
    private static final double DEGREES_PER_METER = 1.0 / 100_000;

    public SearchRadius {
        if (meters < MIN_METERS || meters > MAX_WIDEN_METERS) {
            throw new IllegalArgumentException("SearchRadius must be between " + MIN_METERS + " and " + MAX_WIDEN_METERS + " meters");
        }
    }

    public static SearchRadius ofMeters(int meters) {
        if (meters > MAX_METERS) {
            throw new IllegalArgumentException("SearchRadius cannot exceed " + MAX_METERS + " meters for a user-selected radius");
        }
        return new SearchRadius(meters);
    }

    /** Ampliación en cascada cuando la búsqueda no devuelve resultados (edge case de filtros combinados). */
    public SearchRadius widened() {
        return new SearchRadius(Math.min(meters * 3, MAX_WIDEN_METERS));
    }

    /** Margen en grados del pre-filtro de bounding box usado antes del cálculo exacto de distancia. */
    public static double boundingBoxDegrees(SearchRadius radius) {
        return radius.meters() * DEGREES_PER_METER;
    }
}
