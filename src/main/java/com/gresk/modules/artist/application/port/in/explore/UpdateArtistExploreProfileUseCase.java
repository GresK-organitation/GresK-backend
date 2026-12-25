package com.gresk.modules.artist.application.port.in.explore;

import com.gresk.modules.artist.domain.model.explore.ArtistExploreProfile;

import java.util.UUID;

/** Cambia cómo se presenta un artista propio en Explora. */
public interface UpdateArtistExploreProfileUseCase {

    ArtistExploreProfile execute(UUID artistId, UUID promoterId, ArtistExploreProfile profile);
}
