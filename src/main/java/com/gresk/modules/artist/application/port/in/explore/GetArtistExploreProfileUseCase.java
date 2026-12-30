package com.gresk.modules.artist.application.port.in.explore;

import com.gresk.modules.artist.domain.model.explore.ArtistExploreProfile;

import java.util.UUID;

/** Cómo se presenta un artista propio en Explora; con los valores por defecto si nunca se ha editado. */
public interface GetArtistExploreProfileUseCase {

    ArtistExploreProfile execute(UUID artistId, UUID promoterId);
}
