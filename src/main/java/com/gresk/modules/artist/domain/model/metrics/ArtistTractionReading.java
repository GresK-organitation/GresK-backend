package com.gresk.modules.artist.domain.model.metrics;

/** Lo que dice Bandsintown de un artista ahora mismo; {@code null} en lo que no sepa. */
public record ArtistTractionReading(Integer followers, Integer upcomingShows) {}
