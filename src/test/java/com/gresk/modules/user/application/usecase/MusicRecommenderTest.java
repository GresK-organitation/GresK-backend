package com.gresk.modules.user.application.usecase;

import com.gresk.modules.user.domain.model.GreskArtist;
import com.gresk.modules.user.domain.model.MusicRecommendation;
import com.gresk.modules.user.domain.model.Track;
import com.gresk.modules.user.domain.port.out.ShownArtistsPort;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.recommendation.RecommendationLabel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class MusicRecommenderTest {

    private static final UUID USER = UUID.randomUUID();
    private static final int YEAR = LocalDate.now().getYear();

    /** Lo que hay en Spotify para cada búsqueda; lo que no está no da resultados. */
    private final Map<String, List<Track>> spotify = new HashMap<>();
    private final List<String> searches = new ArrayList<>();
    private final List<GreskArtist> artists = new ArrayList<>();
    private final Set<String> shown = new HashSet<>();

    private final MusicRecommender recommender = new MusicRecommender((query, limit) -> {
        searches.add(query);
        return spotify.getOrDefault(query, List.of());
    }, (genres, city) -> artists, new ShownArtistsPort() {
        @Override
        public Set<String> getShownIds(UUID userId) {
            return Set.copyOf(shown);
        }

        @Override
        public void markShown(UUID userId, Set<String> spotifyArtistIds) {
            shown.addAll(spotifyArtistIds);
        }
    });

    @Test
    @DisplayName("Primero los artistas de GresK, y con tres ya no busca nada más")
    void artistasDeGresk() {
        for (String name : List.of("A", "B", "C", "D")) artist(name);

        assertThat(recommend(MusicGenre.ROCK)).extracting(MusicRecommendation::artistName).containsExactly("A", "B", "C");
        assertThat(searches).hasSize(3);
        assertThat(shown).containsExactlyInAnyOrder("id-A", "id-B", "id-C");
    }

    @Test
    void noRepiteLosArtistasDeGreskQueYaHaVisto() {
        artist("A");
        artist("B");
        shown.add("id-A");

        assertThat(recommend(MusicGenre.ROCK)).singleElement().satisfies(track -> {
            assertThat(track.artistName()).isEqualTo("B");
            assertThat(track.isGresKArtist()).isTrue();
            assertThat(track.label()).isEqualTo(RecommendationLabel.NUEVO_ARTISTA);
        });
    }

    @Test
    void unArtistaSinCancionesNoCuentaComoVisto() {
        artists.add(new GreskArtist("id-A", "A", false, null, null, null));

        assertThat(recommend(MusicGenre.ROCK)).isEmpty();
        assertThat(shown).isEmpty();
    }

    @Test
    @DisplayName("Después sus géneros: su ciudad, el último año y los últimos cinco, sin las canciones muy conocidas")
    void porGenero() {
        String lastYears = "genre:\"jazz\" year:%d-%d".formatted(YEAR - 4, YEAR);
        spotify.put(lastYears, List.of(track("Famosa", 50), track("Poco conocida", 49)));

        assertThat(recommend(MusicGenre.JAZZ)).singleElement().satisfies(track -> {
            assertThat(track.trackName()).isEqualTo("Poco conocida");
            assertThat(track.genre()).isEqualTo(MusicGenre.JAZZ);
            assertThat(track.label()).isEqualTo(RecommendationLabel.ACORDE_A_TUS_GUSTOS);
            assertThat(track.isGresKArtist()).isFalse();
        });
        assertThat(searches.subList(0, 3)).containsExactly(
                "Barcelona genre:\"jazz\" year:%d-%d".formatted(YEAR - 1, YEAR),
                "genre:\"jazz\" year:%d-%d".formatted(YEAR - 1, YEAR), lastYears);
    }

    @Test
    void siFaltanCompletaConEscenaLocalDeCualquierGenero() {
        spotify.put("genre:\"indie\" year:2023-2026", List.of(track("Indie", 10)));
        spotify.put("genre:\"flamenco\" year:2022-2026", List.of(track("Demasiado conocida", 40)));

        assertThat(recommend(MusicGenre.METAL)).singleElement().satisfies(track -> {
            assertThat(track.trackName()).isEqualTo("Indie");
            assertThat(track.label()).isEqualTo(RecommendationLabel.ESCENA_UNDERGROUND);
        });
    }

    @Test
    void sinGenerosNoPreguntaPorArtistasDeGresk() {
        artist("A");

        assertThat(recommend()).isEmpty();
        assertThat(shown).isEmpty();
    }

    private List<MusicRecommendation> recommend(MusicGenre... genres) {
        return recommender.recommend(USER, Set.of(genres), "Barcelona");
    }

    private void artist(String name) {
        artists.add(new GreskArtist("id-" + name, name, false, null, null, null));
        spotify.put("artist:\"" + name + "\"", List.of(new Track("Canción de " + name, name, "url", null, 90)));
    }

    private static Track track(String name, int popularity) {
        return new Track(name, "Grupo", "url", "img", popularity);
    }
}
