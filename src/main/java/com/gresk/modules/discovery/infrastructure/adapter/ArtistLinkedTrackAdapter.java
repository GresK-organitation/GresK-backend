package com.gresk.modules.discovery.infrastructure.adapter;

import com.gresk.modules.artist.domain.model.Artist;
import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.artist.domain.model.valueobject.SpotifyProfile;
import com.gresk.modules.artist.domain.port.out.ArtistRepositoryPort;
import com.gresk.modules.discovery.domain.model.proximity.LinkedTrack;
import com.gresk.modules.discovery.domain.port.out.ArtistLinkedTrackPort;
import com.gresk.shared.infrastructure.spotify.SpotifyApiClient;
import com.gresk.shared.infrastructure.spotify.SpotifyDto;
import com.gresk.shared.infrastructure.spotify.SpotifyTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Resuelve la canción del radar reutilizando el top-tracks de Spotify que ya obtiene
 * {@link SpotifyApiClient} (hasta ahora sin usar fuera del dashboard de usuario) — no se
 * construye hosting de audio propio para el MVP. Si el artista no está vinculado a Spotify
 * ({@code SizeTier.NO_SPOTIFY}) o ningún top-track tiene preview, se degrada a
 * {@link LinkedTrack#none()}: la tarjeta no promete "escúchalo" (edge case documentado en el
 * análisis). Spotify no expone un endpoint de top-tracks para varios artistas a la vez, así
 * que la tanda se resuelve lanzando las llamadas en paralelo (en vez de una por una en
 * secuencia) para no multiplicar la latencia por el número de resultados del radar.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ArtistLinkedTrackAdapter implements ArtistLinkedTrackPort {

    /** Mercado por defecto: catálogo de GresK centrado en España. */
    private static final String DEFAULT_MARKET = "ES";

    private final ArtistRepositoryPort artistRepositoryPort;
    private final SpotifyApiClient spotifyApiClient;
    private final SpotifyTokenService tokenService;

    @Override
    public Map<ArtistId, LinkedTrack> resolveTopTracks(Set<ArtistId> artistIds) {
        List<CompletableFuture<Map.Entry<ArtistId, LinkedTrack>>> pending = artistIds.stream()
                .map(artistId -> CompletableFuture.supplyAsync(() -> Map.entry(artistId, resolveOne(artistId))))
                .toList();

        return pending.stream()
                .map(CompletableFuture::join)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    private LinkedTrack resolveOne(ArtistId artistId) {
        Optional<Artist> artist = artistRepositoryPort.findById(artistId);
        if (artist.isEmpty()) return LinkedTrack.none();

        SpotifyProfile spotifyProfile = artist.get().getSpotifyProfile();
        if (spotifyProfile == null || !spotifyProfile.isLinked()) return LinkedTrack.none();

        try {
            String token = tokenService.getBearerToken();
            SpotifyDto.ArtistTopTracksResponse response =
                    spotifyApiClient.getArtistTopTracks(token, spotifyProfile.artistId(), DEFAULT_MARKET);
            return firstPlayableTrack(response.tracks());
        } catch (Exception ex) {
            log.warn("No se pudo resolver el top-track de Spotify para el artista {}: {}", artistId, ex.getMessage());
            return LinkedTrack.none();
        }
    }

    private LinkedTrack firstPlayableTrack(List<SpotifyDto.SpotifyTrackDTO> tracks) {
        return tracks.stream()
                .filter(track -> track.previewUrl() != null && !track.previewUrl().isBlank())
                .findFirst()
                .map(track -> LinkedTrack.ofSpotifyPreview(track.name(), track.previewUrl()))
                .orElse(LinkedTrack.none());
    }
}
