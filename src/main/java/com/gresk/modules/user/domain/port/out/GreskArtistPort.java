package com.gresk.modules.user.domain.port.out;

import com.gresk.modules.user.domain.model.GreskArtist;
import com.gresk.shared.domain.MusicGenre;

import java.util.List;
import java.util.Set;

/** Artistas de GresK con perfil de Spotify. */
public interface GreskArtistPort {

    /** @param city en la que se mira si tocan esta semana */
    List<GreskArtist> findByGenres(Set<MusicGenre> genres, String city);
}
