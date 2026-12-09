package com.gresk.modules.discovery.domain.port.out;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.model.proximity.LinkedTrack;

import java.util.Map;
import java.util.Set;

/**
 * Resuelve la canción a mostrar para cada artista de una tanda de resultados del radar.
 * La implementación delega en Spotify (top-tracks) cuando el artista está vinculado; si no
 * ({@code SizeTier.NO_SPOTIFY}), devuelve {@link LinkedTrack#none()} — el MVP no incluye
 * subida de audio propio (ver análisis). Spotify no ofrece un endpoint de top-tracks para
 * varios artistas a la vez, así que la resolución por lote es responsabilidad de la
 * implementación (p. ej. lanzando las llamadas en paralelo en vez de secuencialmente).
 */
public interface ArtistLinkedTrackPort {
    Map<ArtistId, LinkedTrack> resolveTopTracks(Set<ArtistId> artistIds);
}
