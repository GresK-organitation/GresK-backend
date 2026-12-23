package com.gresk.modules.artist.domain.port.out.metrics;

import com.gresk.modules.artist.domain.model.metrics.ArtistTractionReading;

import java.util.Optional;

/**
 * Puerto de dominio hacia la integración Bandsintown, análogo a
 * ArtistMetricsPort.
 */
public interface ArtistTractionPort {
    Optional<ArtistTractionReading> fetchTraction(String artistName);
}
