package com.gresk.modules.discovery.application.port.in.search;

import com.gresk.modules.discovery.application.dto.ArtistDiscoveryDetail;
import com.gresk.shared.domain.id.ArtistId;

/** La ficha de un artista para los fans. */
public interface GetArtistDiscoveryDetailUseCase {

    ArtistDiscoveryDetail execute(ArtistId artistId);
}
