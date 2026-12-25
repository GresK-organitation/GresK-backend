package com.gresk.modules.discovery.domain.port.out;

import com.gresk.modules.discovery.domain.model.profile.MusicBrainzArtistInfo;

import java.util.Optional;

/** Datos de un artista en MusicBrainz, que solo admite una petición por segundo. */
public interface MusicBrainzLookupPort {

    /** El primer resultado para ese nombre; vacío si no hay ninguno o si MusicBrainz no responde. */
    Optional<MusicBrainzArtistInfo> searchByName(String artistName);
}
