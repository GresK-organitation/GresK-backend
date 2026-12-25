package com.gresk.modules.discovery.domain.port.out;

import com.gresk.modules.discovery.domain.model.nearby.LinkedTrack;

import java.util.Collection;
import java.util.Map;

/** La canción con la que se presenta a cada artista del radar. */
public interface ArtistLinkedTrackPort {

    /** Por id de Spotify. No están los artistas sin ninguna canción que se pueda escuchar ni aquellos que no se han podido consultar. */
    Map<String, LinkedTrack> findTopTracks(Collection<String> spotifyArtistIds);
}
