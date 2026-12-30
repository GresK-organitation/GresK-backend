package com.gresk.modules.user.infrastructure.adapter.artist;

import com.gresk.modules.artist.api.ArtistCatalogApi;
import com.gresk.modules.artist.api.SpotifyArtistView;
import com.gresk.modules.event.api.EventCatalogApi;
import com.gresk.modules.user.domain.model.GreskArtist;
import com.gresk.modules.user.domain.port.out.GreskArtistPort;
import com.gresk.shared.domain.MusicGenre;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Une los artistas con sus conciertos de esta semana. Se guarda una hora: ni unos ni otros cambian por minutos. */
@Component
@RequiredArgsConstructor
public class GreskArtistAdapter implements GreskArtistPort {

    private final ArtistCatalogApi artists;
    private final EventCatalogApi events;

    @Override
    @Cacheable(value = "greskArtistsByGenre", key = "#genres.toString() + #city")
    public List<GreskArtist> findByGenres(Set<MusicGenre> genres, String city) {
        List<SpotifyArtistView> found = artists.findOnSpotify(genres);
        Instant now = Instant.now();
        Set<UUID> playing = events.findArtistsPlaying(found.stream().map(SpotifyArtistView::id).toList(), city,
                now.plus(1, ChronoUnit.DAYS), now.plus(7, ChronoUnit.DAYS));
        return found.stream()
                .map(artist -> new GreskArtist(artist.spotifyId(), artist.name(), playing.contains(artist.id()),
                        artist.lastRelease(), artist.popularity(), artist.previousPopularity()))
                .collect(Collectors.toMap(GreskArtist::spotifyId, artist -> artist, GreskArtistAdapter::merge, LinkedHashMap::new)).values()
                .stream().toList();
    }

    /** Varias promotoras pueden llevar al mismo artista: se recomienda una vez, y toca esta semana si toca con alguna. */
    private static GreskArtist merge(GreskArtist first, GreskArtist other) {
        return first.playingThisWeek() ? first : other;
    }
}
