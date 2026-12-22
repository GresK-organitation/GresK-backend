package com.gresk.modules.user.integration;

import com.gresk.support.AbstractIntegrationTest;
import com.gresk.support.ExternalServices;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;

import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.image;
import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** El perfil del fan por HTTP contra PostgreSQL, con Spotify y Cloudinary simulados. */
class UserProfileIT extends AbstractIntegrationTest {

    private static final UUID SEEDED_PROMOTER = UUID.fromString("11111111-1111-1111-1111-111111111101");
    private static final ZoneId MADRID = ZoneId.of("Europe/Madrid");

    @Autowired private MockMvc mvc;
    @Autowired private JdbcTemplate jdbc;

    @Test
    @DisplayName("El panel trae los datos del fan y el próximo concierto de su ciudad y sus géneros, en hora de Madrid")
    void panel() throws Exception {
        String city = "Ciudad " + UUID.randomUUID();
        UUID user = user(city, "FLAMENCO");
        ZonedDateTime date = ZonedDateTime.of(LocalDate.now(MADRID).plusDays(3), LocalTime.of(21, 30), MADRID);
        UUID event = event(city, "FLAMENCO", date);
        event("Otra ciudad", "FLAMENCO", date.minusDays(1));
        event(city, "METAL", date.minusDays(1));

        mvc.perform(get("/api/v1/users/me/dashboard").with(fan(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(user.toString()))
                .andExpect(jsonPath("$.name").value("Fan"))
                .andExpect(jsonPath("$.tier").value("FREE"))
                .andExpect(jsonPath("$.points").value(120))
                .andExpect(jsonPath("$.avatarUrl").value(containsString("https://")))
                .andExpect(jsonPath("$.musicGenres[0]").value("FLAMENCO"))
                .andExpect(jsonPath("$.events", hasSize(1)))
                .andExpect(jsonPath("$.events[0].id").value(event.toString()))
                .andExpect(jsonPath("$.events[0].location").value("Sala Apolo"))
                .andExpect(jsonPath("$.events[0].date").value(date.toLocalDate().toString()))
                .andExpect(jsonPath("$.events[0].time").value("21:30"))
                .andExpect(jsonPath("$.events[0].category").value("FLAMENCO"))
                .andExpect(jsonPath("$.events[0].price").value("18"));
    }

    @Test
    @DisplayName("El panel recomienda música de Spotify con su etiqueta")
    void musica() throws Exception {
        ExternalServices.HTTP.stubFor(post(urlPathEqualTo("/spotify/token")).willReturn(okJson("{\"access_token\":\"t\",\"expires_in\":3600}")));
        ExternalServices.HTTP.stubFor(com.github.tomakehurst.wiremock.client.WireMock.get(urlPathEqualTo("/spotify/search")).willReturn(okJson("""
                {"tracks":{"items":[{"name":"Una canción","popularity":10,"external_urls":{"spotify":"https://open.spotify.com/track/1"},
                  "artists":[{"name":"Un grupo","id":"a1"}],"album":{"name":"Disco","images":[{"url":"https://img.example/1.jpg"}]}}]}}""")));

        mvc.perform(get("/api/v1/users/me/dashboard").with(fan(user("Ciudad " + UUID.randomUUID(), "PUNK"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.music[0].trackName").value("Una canción"))
                .andExpect(jsonPath("$.music[0].artistName").value("Un grupo"))
                .andExpect(jsonPath("$.music[0].spotifyUrl").value("https://open.spotify.com/track/1"))
                .andExpect(jsonPath("$.music[0].label").isNotEmpty());
    }

    @Test
    void siSpotifyFallaElPanelSaleSinMusica() throws Exception {
        mvc.perform(get("/api/v1/users/me/dashboard").with(fan(user("Ciudad " + UUID.randomUUID(), "TRAP"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.music", hasSize(0)));
    }

    @Test
    void editarElPerfil() throws Exception {
        UUID user = user("Barcelona", "ROCK");

        mvc.perform(put("/api/v1/users/me").with(fan(user)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Nombre nuevo\",\"description\":\"Hola\",\"city\":\"Girona\",\"musicGenres\":[\"JAZZ\",\"INDIE\"]}"))
                .andExpect(status().isNoContent());

        assertThat(jdbc.queryForMap("SELECT name, description, city, loyalty_points FROM users WHERE id = ?", user))
                .containsAllEntriesOf(Map.of("name", "Nombre nuevo", "description", "Hola", "city", "Girona", "loyalty_points", 120));
        assertThat(jdbc.queryForList("SELECT genre FROM user_genres WHERE user_id = ?", String.class, user))
                .containsExactlyInAnyOrder("JAZZ", "INDIE");
    }

    @Test
    void cambiarElAvatar() throws Exception {
        UUID user = user("Barcelona", "ROCK");

        mvc.perform(multipart(org.springframework.http.HttpMethod.PATCH, "/api/v1/users/me/avatar").file(image("file")).with(fan(user)))
                .andExpect(status().isNoContent());

        assertThat(jdbc.queryForObject("SELECT avatar_asset_id FROM users WHERE id = ?", String.class, user)).isEqualTo("test/asset");
    }

    @Test
    void misConciertosSiguenEnSuRuta() throws Exception {
        mvc.perform(get("/api/v1/users/me/events").with(fan(user("Barcelona", "ROCK"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content", hasSize(0)));
    }

    @Test
    void soloParaFans() throws Exception {
        mvc.perform(get("/api/v1/users/me/dashboard").with(promoter(UUID.randomUUID()))).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/users/me/dashboard")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/users/me/dashboard").with(fan(UUID.randomUUID())))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("USER_NOT_FOUND"));
    }

    // ── Apoyo ─────────────────────────────────────────────────────────────────

    private UUID user(String city, String genre) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO accounts (id, email, password_hash, status) VALUES (?, ?, 'x', 'ACTIVE')", id, id + "@example.com");
        jdbc.update("INSERT INTO users (id, account_id, email, name, city, loyalty_points) VALUES (?, ?, ?, 'Fan', ?, 120)", id, id, id + "@example.com", city);
        jdbc.update("INSERT INTO user_genres (user_id, genre) VALUES (?, ?)", id, genre);
        return id;
    }

    private UUID event(String city, String genre, ZonedDateTime date) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO events (id, title, promoter_id, status, amount, currency, discounted_amount, total_capacity, available_capacity,
                                    event_date, venue_name_snapshot, venue_city_snapshot)
                VALUES (?, 'Concierto', ?, 'PUBLISHED', 25, 'EUR', 18, 100, 100, ?, 'Sala Apolo', ?)""",
                id, SEEDED_PROMOTER, java.sql.Timestamp.from(date.toInstant()), city);
        jdbc.update("INSERT INTO event_genres (event_id, genre) VALUES (?, ?)", id, genre);
        return id;
    }
}
