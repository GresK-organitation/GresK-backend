package com.gresk.modules.discovery.domain.model.nearby;

/** Radio del radar, en metros: de 200 m a 10 km a petición de la persona, y hasta 15 km si se amplía. */
public record SearchRadius(int meters) {

    private static final int MIN_METERS = 200;
    private static final int MAX_METERS = 10_000;
    private static final int MAX_WIDEN_METERS = 15_000;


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

    /** El triple, sin pasar de 15 km. */
    public SearchRadius widened() {
        return new SearchRadius(Math.min(meters * 3, MAX_WIDEN_METERS));
    }
}
