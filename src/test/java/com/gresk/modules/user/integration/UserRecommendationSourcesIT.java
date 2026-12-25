package com.gresk.modules.user.integration;

import com.gresk.modules.user.api.UserApi;
import com.gresk.modules.user.api.UserView;
import com.gresk.modules.user.domain.model.GreskArtist;
import com.gresk.modules.user.domain.port.out.GreskArtistPort;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.PageQuery;
import com.gresk.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Las consultas de las que salen las recomendaciones y la búsqueda de perfiles, contra PostgreSQL. */
class UserRecommendationSourcesIT extends AbstractIntegrationTest {

    private static final UUID SEEDED_PROMOTER = UUID.fromString("11111111-1111-1111-1111-111111111101");

    @Autowired private GreskArtistPort greskArtists;
    @Autowired private UserApi users;
    @Autowired private JdbcTemplate jdbc;

    @Test
    @DisplayName("Cada artista trae sus dos últimas mediciones y si toca esta semana en la ciudad")
    void artistas() {
        String city = "Ciudad " + UUID.randomUUID();
        UUID measured = artist("Medido", "sp-1");
        snapshot(measured, 0, 60);
        snapshot(measured, 7, 50);
        snapshot(measured, 14, 10);
        UUID playing = artist("Toca", "sp-2");
        concert(playing, city, "PUBLISHED", 3);
        UUID draft = artist("Borrador", "sp-3");
        concert(draft, city, "DRAFT", 3);
        concert(draft, city, "PUBLISHED", 20);
        artist("Sin Spotify", null);

        List<GreskArtist> found = greskArtists.findByGenres(EnumSet.of(MusicGenre.CLASSICAL), city);

        assertThat(found).containsExactlyInAnyOrder(
                new GreskArtist("sp-1", "Medido", false, LocalDate.of(2026, 1, 1), 60, 50),
                new GreskArtist("sp-2", "Toca", true, null, null, null),
                new GreskArtist("sp-3", "Borrador", false, null, null, null));
    }

    @Test
    void laBusquedaMiraNombreYCiudadPorOrdenAlfabeticoYPagina() {
        String key = UUID.randomUUID().toString().substring(0, 8);
        user("Zoe " + key, "Girona");
        user("Ana", "Vila " + key.toUpperCase());
        user("Marc " + key, "Girona");
        user("Otra", "Girona");

        assertThat(users.search(key, new PageQuery(0, 2))).extracting(UserView::name).containsExactly("Ana", "Marc " + key);
        assertThat(users.search(key, new PageQuery(1, 2))).extracting(UserView::name).containsExactly("Zoe " + key);
        assertThat(users.search(key, new PageQuery(0, 1))).singleElement()
                .satisfies(user -> assertThat(user.genres()).containsExactly(MusicGenre.ROCK));
    }

    // ── Apoyo ─────────────────────────────────────────────────────────────────

    private UUID artist(String name, String spotifyId) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO artists (id, promoter_id, name, origin, contact, spotify_artist_id) VALUES (?, ?, ?, 'Barcelona', ?, ?)",
                id, SEEDED_PROMOTER, name, id + "@example.com", spotifyId);
        jdbc.update("INSERT INTO artist_genres (artist_id, genre) VALUES (?, 'CLASSICAL')", id);
        return id;
    }

    private void snapshot(UUID artist, int daysAgo, int popularity) {
        jdbc.update("""
                INSERT INTO artist_metrics_snapshot (id, artist_id, snapshot_date, spotify_popularity, last_release_date)
                VALUES (?, ?, CURRENT_DATE - ?, ?, DATE '2026-01-01')""", UUID.randomUUID(), artist, daysAgo, popularity);
    }

    private void concert(UUID artist, String city, String status, int inDays) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO events (id, title, promoter_id, status, amount, currency, total_capacity, available_capacity, event_date, venue_city_snapshot)
                VALUES (?, 'Concierto', ?, ?, 20, 'EUR', 10, 10, ?, ?)""",
                id, SEEDED_PROMOTER, status, Timestamp.from(Instant.now().plus(inDays, ChronoUnit.DAYS)), city);
        jdbc.update("INSERT INTO event_artists (event_id, position, artist_id) VALUES (?, 0, ?)", id, artist);
    }

    private void user(String name, String city) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO accounts (id, email, password_hash, status) VALUES (?, ?, 'x', 'ACTIVE')", id, id + "@example.com");
        jdbc.update("INSERT INTO users (id, account_id, email, name, city) VALUES (?, ?, ?, ?, ?)", id, id, id + "@example.com", name, city);
        jdbc.update("INSERT INTO user_genres (user_id, genre) VALUES (?, 'ROCK')", id);
    }
}
