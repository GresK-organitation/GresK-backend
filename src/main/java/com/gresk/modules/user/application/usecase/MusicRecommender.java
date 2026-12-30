package com.gresk.modules.user.application.usecase;

import com.gresk.modules.user.domain.model.GreskArtist;
import com.gresk.modules.user.domain.model.MusicRecommendation;
import com.gresk.modules.user.domain.model.Track;
import com.gresk.modules.user.domain.port.out.GreskArtistPort;
import com.gresk.modules.user.domain.port.out.MusicCatalogPort;
import com.gresk.modules.user.domain.port.out.ShownArtistsPort;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.recommendation.RecommendationLabel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Elige hasta tres canciones para un fan. Va por niveles y solo baja al siguiente si faltan:
 *
 * <ol>
 *   <li>Artistas de GresK de sus géneros que no se le hayan enseñado hace poco.</li>
 *   <li>Canciones recientes y poco conocidas de sus géneros, primero de su ciudad.</li>
 *   <li>Escena local, emergente y de sala pequeña, le guste o no ese género.</li>
 * </ol>
 */
@Component
@RequiredArgsConstructor
class MusicRecommender {

    private static final int MAX_RECOMMENDATIONS = 3;
    private static final int SEARCH_SIZE = 10;
    /** Popularidad en Spotify a partir de la que una canción ya es demasiado conocida para el segundo nivel. */
    private static final int WELL_KNOWN = 50;

    /** @param maxPopularity más baja cuanto más pequeña es la escena que se busca */
    private record LocalScene(String query, MusicGenre genre, int maxPopularity) {}

    private static final List<LocalScene> LOCAL_SCENES = List.of(
            new LocalScene("genre:\"indie\" year:2023-2026", MusicGenre.INDIE, 35),
            new LocalScene("genre:\"flamenco\" year:2022-2026", MusicGenre.FLAMENCO, 40),
            new LocalScene("genre:\"spanish rock\" year:2022-2026", MusicGenre.ROCK, 40),
            new LocalScene("genre:\"trap\" year:2024-2026", MusicGenre.TRAP, 40),
            new LocalScene("genre:\"electronic\" year:2025-2026", MusicGenre.ELECTRONIC, 30),
            new LocalScene("genre:\"house\" year:2024-2026", MusicGenre.HOUSE, 35),
            new LocalScene("genre:\"punk\" year:2020-2026", MusicGenre.PUNK, 30),
            new LocalScene("genre:\"latin jazz\" year:2021-2026", MusicGenre.LATIN_JAZZ, 25),
            new LocalScene("genre:\"hip-hop\" year:2024-2026", MusicGenre.HIP_HOP, 40),
            new LocalScene("genre:\"reggaeton\" year:2025-2026", MusicGenre.REGGAETON, 45));

    private final MusicCatalogPort catalog;
    private final GreskArtistPort greskArtists;
    private final ShownArtistsPort shownArtists;

    List<MusicRecommendation> recommend(UUID userId, Set<MusicGenre> genres, String city) {
        Set<MusicRecommendation> chosen = new LinkedHashSet<>();
        addGreskArtists(chosen, userId, genres, city);
        for (MusicGenre genre : genres) {
            if (chosen.size() >= MAX_RECOMMENDATIONS) break;
            firstLessKnownThan(WELL_KNOWN, searchGenre(genre, city))
                    .ifPresent(track -> chosen.add(MusicRecommendation.of(track, genre, RecommendationLabel.ACORDE_A_TUS_GUSTOS, false)));
        }
        for (LocalScene scene : LOCAL_SCENES) {
            if (chosen.size() >= MAX_RECOMMENDATIONS) break;
            firstLessKnownThan(scene.maxPopularity(), catalog.search(scene.query(), SEARCH_SIZE))
                    .ifPresent(track -> chosen.add(MusicRecommendation.of(track, scene.genre(), RecommendationLabel.ESCENA_UNDERGROUND, false)));
        }
        return List.copyOf(chosen);
    }

    private void addGreskArtists(Set<MusicRecommendation> chosen, UUID userId, Set<MusicGenre> genres, String city) {
        if (genres.isEmpty()) return;
        MusicGenre genre = genres.iterator().next();
        Set<String> alreadyShown = shownArtists.getShownIds(userId);
        Set<String> newlyShown = new HashSet<>();
        for (GreskArtist artist : greskArtists.findByGenres(genres, city)) {
            if (chosen.size() >= MAX_RECOMMENDATIONS) break;
            if (alreadyShown.contains(artist.spotifyId())) continue;
            catalog.search("artist:\"" + artist.name() + "\"", 5).stream().findFirst().ifPresent(track -> {
                chosen.add(MusicRecommendation.of(track, genre, artist.label(LocalDate.now()), true));
                newlyShown.add(artist.spotifyId());
            });
        }
        if (!newlyShown.isEmpty()) shownArtists.markShown(userId, newlyShown);
    }

    /** Lo último de su ciudad; si no hay, lo último del género, y si tampoco, lo de los últimos años. */
    private List<Track> searchGenre(MusicGenre genre, String city) {
        int year = LocalDate.now().getYear();
        String lastYear = "genre:\"%s\" year:%d-%d".formatted(genre.getSpotifyKey(), year - 1, year);
        String lastYears = "genre:\"%s\" year:%d-%d".formatted(genre.getSpotifyKey(), year - 4, year);
        for (String query : List.of(city + " " + lastYear, lastYear, lastYears)) {
            List<Track> tracks = catalog.search(query, SEARCH_SIZE);
            if (!tracks.isEmpty()) return tracks;
        }
        return List.of();
    }

    private static Optional<Track> firstLessKnownThan(int popularity, List<Track> tracks) {
        return tracks.stream().filter(track -> track.popularity() < popularity).findFirst();
    }
}
