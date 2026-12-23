package com.gresk.modules.artist.domain.port.out.profile;

import com.gresk.modules.artist.domain.model.profile.ArtistSummary;
import com.gresk.shared.domain.id.ArtistId;

import java.time.Instant;
import java.util.Collection;
import java.util.Map;

/** La actividad de los artistas: sale de sus eventos, reservas, contratos y avisos. */
public interface ArtistSummaryRepository {

    /** El resumen de cada uno de esos artistas. */
    Map<ArtistId, ArtistSummary> findByArtistIds(Collection<ArtistId> ids, Instant now);
}
