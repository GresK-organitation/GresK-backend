package com.gresk.modules.artist.domain.port.out;

import com.gresk.modules.artist.domain.model.ArtistSummary;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;

import java.time.Instant;
import java.util.Map;

public interface ArtistSummaryQueryPort {

    /** Resumen de cada artista de la promotora, por id de artista. Los artistas sin actividad no aparecen. */
    Map<String, ArtistSummary> findByPromoterId(PromoterId promoterId, Instant now);
}
