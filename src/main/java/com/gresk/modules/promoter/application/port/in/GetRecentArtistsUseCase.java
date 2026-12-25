package com.gresk.modules.promoter.application.port.in;

import com.gresk.modules.promoter.domain.model.RecentArtist;

import java.util.List;
import java.util.UUID;

/** Los últimos diez artistas que ha programado, para sugerirlos al crear un concierto. */
public interface GetRecentArtistsUseCase {

    List<RecentArtist> execute(UUID promoterId);
}
