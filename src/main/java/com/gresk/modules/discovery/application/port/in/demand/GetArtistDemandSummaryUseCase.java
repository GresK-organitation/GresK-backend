package com.gresk.modules.discovery.application.port.in.demand;

import com.gresk.modules.discovery.application.dto.ArtistDemandSummary;
import com.gresk.shared.domain.id.ArtistId;

/** Cuánta gente pide a un artista. */
public interface GetArtistDemandSummaryUseCase {

    ArtistDemandSummary execute(ArtistId artistId);
}
