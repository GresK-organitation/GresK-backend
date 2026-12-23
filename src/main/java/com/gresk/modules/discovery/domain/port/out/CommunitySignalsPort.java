package com.gresk.modules.discovery.domain.port.out;

import com.gresk.modules.discovery.domain.model.profile.CommunitySignals;
import com.gresk.shared.domain.id.ArtistId;

/** Lo que la comunidad ha hecho con un artista, contado en las reseñas, los diarios y los votos. */
public interface CommunitySignalsPort {

    CommunitySignals findSignals(ArtistId artistId);
}
