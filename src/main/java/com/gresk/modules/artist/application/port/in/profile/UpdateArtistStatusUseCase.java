package com.gresk.modules.artist.application.port.in.profile;

import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.model.profile.ArtistStatus;

import java.util.UUID;

/** Cambia en qué punto está la relación con un artista propio. */
public interface UpdateArtistStatusUseCase {

    Artist execute(UUID artistId, UUID promoterId, ArtistStatus status);
}
