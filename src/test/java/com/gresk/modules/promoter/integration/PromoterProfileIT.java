package com.gresk.modules.promoter.integration;

import com.gresk.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.image;
import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** El perfil y el panel de la promotora por HTTP, con cifras calculadas en PostgreSQL. */
class PromoterProfileIT extends AbstractIntegrationTest {

    @Autowired private MockMvc mvc;
    @Autowired private JdbcTemplate jdbc;

    @Test
    void miPerfil() throws Exception {
        UUID promoter = newPromoter("ACTIVE", "Barcelona");

        mvc.perform(get("/api/v1/promoters/me").with(promoter(promoter)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(promoter.toString()))
                .andExpect(jsonPath("$.name").value("Sala"))
                .andExpect(jsonPath("$.email").value(promoter + "@example.com"))
                .andExpect(jsonPath("$.street").value("Carrer Nou 1"))
                .andExpect(jsonPath("$.city").value("Barcelona"))
                .andExpect(jsonPath("$.country").value("España"))
                .andExpect(jsonPath("$.logoUrl").isNotEmpty())
                .andExpect(jsonPath("$.musicalGenres[0]").value("INDIE"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty());
    }

    @Test
    @DisplayName("Con la cuenta sin aprobar, el perfil y el panel responden 403")
    void sinAprobar() throws Exception {
        UUID promoter = newPromoter("PENDING", "Barcelona");
        for (String path : new String[]{"/me", "/me/dashboard"}) {
            mvc.perform(get("/api/v1/promoters" + path).with(promoter(promoter)))
                    .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("PROMOTER_NOT_ACTIVE"));
        }
        mvc.perform(get("/api/v1/promoters/me").with(fan(promoter))).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/promoters/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void editarElPerfilYElLogo() throws Exception {
        UUID promoter = newPromoter("ACTIVE", "Barcelona");

        mvc.perform(put("/api/v1/promoters/me").with(promoter(promoter)).contentType(MediaType.APPLICATION_JSON).content("""
                        {"name":"Otra sala","city":"Girona","country":"España","address":"Plaça 2","description":"Hola","musicalGenres":["JAZZ"]}"""))
                .andExpect(status().isNoContent());
        mvc.perform(multipart(HttpMethod.PATCH, "/api/v1/promoters/me/logo").file(image("file")).with(promoter(promoter)))
                .andExpect(status().isNoContent());

        assertThat(jdbc.queryForMap("SELECT name, city, street, description, phone, logo_asset_id FROM promoters WHERE id = ?", promoter))
                .containsAllEntriesOf(Map.of("name", "Otra sala", "city", "Girona", "street", "Plaça 2", "description", "Hola",
                        "phone", "600000000", "logo_asset_id", "test/asset"));
        assertThat(jdbc.queryForList("SELECT genre FROM promoter_genres WHERE promoter_id = ?", String.class, promoter)).containsExactly("JAZZ");
    }

    @Test
    @DisplayName("Las cifras del panel y de los eventos salen de las entradas vendidas")
    void cifras() throws Exception {
        UUID promoter = newPromoter("ACTIVE", "Barcelona");
        UUID event = event(promoter, "PUBLISHED", Instant.now().plus(5, ChronoUnit.DAYS));
        event(promoter, "DRAFT", Instant.now().plus(9, ChronoUnit.DAYS));
        ticket(event, "PURCHASED", 20);
        ticket(event, "PURCHASED", 15);
        ticket(event, "CANCELLED", 20);

        mvc.perform(get("/api/v1/promoters/me/dashboard").with(promoter(promoter)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Sala"))
                .andExpect(jsonPath("$.totalRevenue").value(35.0))
                .andExpect(jsonPath("$.totalEvents").value(1))
                .andExpect(jsonPath("$.totalAttendees").value(2))
                .andExpect(jsonPath("$.sellThrough").value(20.0))
                .andExpect(jsonPath("$.activeEvents").value(1))
                .andExpect(jsonPath("$.pendingEvents").value(1))
                .andExpect(jsonPath("$.averageRating").value(0.0))
                .andExpect(jsonPath("$.avgTicketPrice").value(20.0));

        mvc.perform(get("/api/v1/promoters/me/events").with(promoter(promoter)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].status").value("DRAFT"))
                .andExpect(jsonPath("$[1].id").value(event.toString()))
                .andExpect(jsonPath("$[1].ticketsSold").value(2))
                .andExpect(jsonPath("$[1].revenue").value(35.0))
                .andExpect(jsonPath("$[1].price").value(20.0))
                .andExpect(jsonPath("$[1].conversionRate").value(20.0))
                .andExpect(jsonPath("$[1].genre").value("ROCK"));
    }

    @Test
    @DisplayName("La demanda de mi ciudad agrupa los votos por artista y cuenta los de asistentes verificados")
    void demanda() throws Exception {
        String city = "Vila " + UUID.randomUUID().toString().substring(0, 8);
        UUID promoter = newPromoter("ACTIVE", city);
        UUID event = event(promoter, "FINISHED", Instant.now().minus(5, ChronoUnit.DAYS));
        UUID artist = artist(promoter, "Grupo A");
        UUID other = artist(promoter, "Grupo B");
        jdbc.update("INSERT INTO event_artists (event_id, position, artist_id) VALUES (?, 0, ?)", event, artist);
        UUID verified = vote(artist, city);
        vote(artist, city);
        vote(other, city);
        review(verified, event);

        mvc.perform(get("/api/v1/promoters/me/bring-them/demand").with(promoter(promoter)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].artistName").value("Grupo A"))
                .andExpect(jsonPath("$[0].activeCount").value(2))
                .andExpect(jsonPath("$[0].verifiedAttendeeCount").value(1))
                .andExpect(jsonPath("$[0].verifiedAttendeeShare").value(0.5));
        mvc.perform(get("/api/v1/promoters/me/bring-them/demand").param("citySlug", city).param("minVotes", "2").with(promoter(promoter)))
                .andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/v1/promoters/me/dashboard").with(promoter(promoter)))
                .andExpect(jsonPath("$.bringThemLeadsInMyCity").value(2))
                .andExpect(jsonPath("$.bringThemNewVotesLast7Days").value(3));
        mvc.perform(get("/api/v1/promoters/me/artists/recent").with(promoter(promoter)))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(artist.toString()))
                .andExpect(jsonPath("$[0].name").value("Grupo A"));
    }

    // ── Apoyo ─────────────────────────────────────────────────────────────────

    private UUID account(String status) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO accounts (id, email, password_hash, status) VALUES (?, ?, 'x', ?)", id, id + "@example.com", status);
        return id;
    }

    private UUID newPromoter(String status, String city) {
        UUID id = account(status);
        jdbc.update("""
                INSERT INTO promoters (id, account_id, email, name, street, city, country, phone)
                VALUES (?, ?, ?, 'Sala', 'Carrer Nou 1', ?, 'España', '600000000')""", id, id, id + "@example.com", city);
        jdbc.update("INSERT INTO promoter_genres (promoter_id, genre) VALUES (?, 'INDIE')", id);
        return id;
    }

    private UUID user() {
        UUID id = account("ACTIVE");
        jdbc.update("INSERT INTO users (id, account_id, email, name, city) VALUES (?, ?, ?, 'Fan', 'Barcelona')", id, id, id + "@example.com");
        return id;
    }

    private UUID event(UUID promoter, String status, Instant date) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO events (id, title, promoter_id, status, amount, currency, total_capacity, available_capacity, event_date,
                                    venue_name_snapshot, venue_city_snapshot)
                VALUES (?, 'Concierto', ?, ?, 20, 'EUR', 10, 8, ?, 'Sala Apolo', 'Barcelona')""", id, promoter, status, Timestamp.from(date));
        jdbc.update("INSERT INTO event_genres (event_id, genre) VALUES (?, 'ROCK')", id);
        return id;
    }

    private UUID ticket(UUID event, String status, int price) {
        return ticket(user(), event, status, price);
    }

    private UUID ticket(UUID user, UUID event, String status, int price) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO tickets (id, user_id, event_id, qr_code, status, purchased_at, price_paid) VALUES (?, ?, ?, ?, ?, now(), ?)",
                id, user, event, id.toString(), status, price);
        return id;
    }

    private UUID artist(UUID promoter, String name) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO artists (id, promoter_id, name, origin, contact) VALUES (?, ?, ?, 'Barcelona', ?)", id, promoter, name, id + "@example.com");
        return id;
    }

    private UUID vote(UUID artist, String city) {
        UUID user = user();
        jdbc.update("INSERT INTO artist_demand_signals (id, artist_id, user_id, city, city_slug, first_raised_at) VALUES (?, ?, ?, ?, ?, now())",
                UUID.randomUUID(), artist, user, city, city.toLowerCase().replace(' ', '-'));
        return user;
    }

    private void review(UUID user, UUID event) {
        jdbc.update("""
                INSERT INTO reviews (id, user_id, event_id, ticket_id, artist_rating, sound_rating, ambience_rating, venue_rating,
                                     setlist_rating, overall_rating, attendance_verification, created_at, updated_at)
                VALUES (?, ?, ?, ?, 5, 5, 5, 5, 5, 5, 'TICKET_VERIFIED', now(), now())""", UUID.randomUUID(), user, event, ticket(user, event, "USED", 20));
    }
}
