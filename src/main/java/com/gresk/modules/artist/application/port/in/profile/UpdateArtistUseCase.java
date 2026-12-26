package com.gresk.modules.artist.application.port.in.profile;

import com.gresk.modules.artist.application.command.profile.SaveArtistCommand;
import com.gresk.modules.artist.domain.model.profile.Artist;

import java.util.UUID;

/** Edita la ficha entera de un artista propio. Sin foto nueva, conserva la que tenía. */
public interface UpdateArtistUseCase {

    Artist execute(UUID artistId, SaveArtistCommand command);
}
