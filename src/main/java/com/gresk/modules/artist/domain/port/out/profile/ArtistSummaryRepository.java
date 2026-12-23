package com.gresk.modules.artist.domain.port.out.profile;

import com.gresk.modules.artist.domain.model.profile.ArtistSummary;
import com.gresk.shared.domain.id.PromoterId;

import java.time.Instant;
import java.util.Map;

public interface ArtistSummaryRepository {

    /** Resumen de cada artista de la promotora, por id de artista. Los artistas sin actividad no aparecen. */
    Map<String, ArtistSummary> findByPromoterId(PromoterId promoterId, Instant now);
}
