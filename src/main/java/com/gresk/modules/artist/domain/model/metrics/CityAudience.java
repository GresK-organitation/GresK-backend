package com.gresk.modules.artist.domain.model.metrics;

import java.util.Objects;

/** Cuánto público tiene un artista en una ciudad, según una fuente. */
public record CityAudience(String city, String country, Integer audienceScore, TractionSource source) {

    public CityAudience {
        Objects.requireNonNull(city);
        Objects.requireNonNull(country);
        Objects.requireNonNull(source);
    }
}
