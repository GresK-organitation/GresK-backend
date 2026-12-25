package com.gresk.modules.user.domain.port.out;

import com.gresk.modules.user.domain.model.Track;

import java.util.List;

/** Búsqueda de canciones en Spotify. */
public interface MusicCatalogPort {

    /**
     * @param query en la sintaxis de búsqueda de Spotify
     * @return vacía si no hay resultados o si Spotify no responde: una recomendación menos no es un error
     */
    List<Track> search(String query, int limit);
}
