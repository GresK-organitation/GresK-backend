package com.gresk.modules.artist.domain.port.out.metrics;

import com.gresk.modules.artist.domain.model.metrics.ArtistTractionReading;

import java.util.Optional;

/** Tracción de un artista en Bandsintown, que solo se puede buscar por nombre. */
public interface ArtistTractionPort {

    /** Vacío si Bandsintown no lo conoce o no responde. */
    Optional<ArtistTractionReading> fetchTraction(String artistName);
}
