package com.gresk.modules.discovery.domain.model.nearby;

/** Radio del radar, en metros: de 200 m a 15 km. */
public record SearchRadius(int meters) {

    private static final int MIN_METERS = 200;
    private static final int MAX_METERS = 15_000;

    public SearchRadius {
        if (meters < MIN_METERS || meters > MAX_METERS) {
            throw new IllegalArgumentException("El radio va de " + MIN_METERS + " a " + MAX_METERS + " metros");
        }
    }

    /** El triple, sin pasar de 15 km. */
    public SearchRadius widened() {
        return new SearchRadius(Math.min(meters * 3, MAX_METERS));
    }
}
