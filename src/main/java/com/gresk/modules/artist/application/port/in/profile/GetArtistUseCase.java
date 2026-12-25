package com.gresk.modules.artist.application.port.in.profile;

import com.gresk.modules.artist.domain.model.profile.Artist;

import java.util.UUID;

/** La ficha de un artista propio. */
public interface GetArtistUseCase {

    Artist execute(UUID artistId, UUID promoterId);
}
