package com.gresk.modules.artist.application.port.in.profile;

import java.util.UUID;

/** Borra a un artista propio con su EPK, su equipo, sus músicos y su historial de métricas. */
public interface DeleteArtistUseCase {

    void execute(UUID artistId, UUID promoterId);
}
