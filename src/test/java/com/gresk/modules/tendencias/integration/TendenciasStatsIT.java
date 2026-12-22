package com.gresk.modules.tendencias.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/** Las estadísticas leen eventos, reseñas y entradas con SQL propio: aquí se comprueba contra PostgreSQL. */
class TendenciasStatsIT extends AbstractIntegrationTest {

    private static final UUID PROMOTER = UUID.fromString("11111111-1111-1111-1111-111111111101");
    /** Un mes en el que no hay más datos. */
    private static final String[] MONTH = {"2035-03-01T00:00:00Z", "2035-04-01T00:00:00Z"};

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;
    @Autowired private JdbcTemplate jdbc;

    @Test
    void lasEstadisticasDeUnMes() throws Exception {
        UUID artist = UUID.randomUUID();
        UUID event = UUID.randomUUID();
        UUID user = UUID.randomUUID();
        UUID ticket = UUID.randomUUID();
        jdbc.update("INSERT INTO artists (id, promoter_id, name, origin, contact) VALUES (?, ?, 'Banda', 'Barcelona', 'a@test.com')", artist, PROMOTER);
        jdbc.update("""
                INSERT INTO events (id, title, promoter_id, status, event_date, amount, currency, total_capacity, available_capacity,
                                    venue_name_snapshot, venue_latitude_snapshot, venue_longitude_snapshot)
                VALUES (?, 'Bolo', ?, 'PUBLISHED', '2035-03-15T20:00:00Z', 20, 'EUR', 100, 25, 'Sala Lejana', 10.0, 10.0)""", event, PROMOTER);
        jdbc.update("INSERT INTO event_artists (event_id, artist_id, position) VALUES (?, ?, 0)", event, artist);
        jdbc.update("INSERT INTO event_genres (event_id, genre) VALUES (?, 'INDIE')", event);
        jdbc.update("INSERT INTO accounts (id, email, password_hash, status) VALUES (?, ?, 'x', 'ACTIVE')", user, user + "@example.com");
        jdbc.update("INSERT INTO users (id, account_id, email, name, city) VALUES (?, ?, ?, 'Persona', 'Madrid')", user, user, user + "@example.com");
        jdbc.update("INSERT INTO tickets (id, user_id, event_id, qr_code, status, purchased_at, price_paid) VALUES (?, ?, ?, ?, 'PURCHASED', now(), 20)",
                ticket, user, event, ticket.toString());
        jdbc.update("""
                INSERT INTO reviews (id, user_id, event_id, ticket_id, artist_rating, sound_rating, ambience_rating, venue_rating, setlist_rating,
                                     overall_rating, points_awarded, status, created_at, updated_at, attendance_verification)
                VALUES (?, ?, ?, ?, 4, 4, 4, 4, 4, 4, 50, 'PUBLISHED', '2035-03-16T10:00:00Z', now(), 'UNVERIFIED')""",
                UUID.randomUUID(), user, event, ticket);

        assertThat(stats("artists/most-reviewed", "from", MONTH[0], "to", MONTH[1])).contains(artist.toString(), "Banda");
        assertThat(stats("artists/top-rated", "minReviews", "1", "limit", "100")).contains(artist.toString());
        assertThat(stats("events/most-discussed", "from", MONTH[0], "to", MONTH[1])).contains(event.toString());
        assertThat(stats("events/highest-sell-through", "from", MONTH[0], "to", MONTH[1])).contains(event.toString(), "75");
        assertThat(stats("venues/most-visited", "from", MONTH[0], "to", MONTH[1])).contains("Sala Lejana");
        assertThat(stats("genres/trending", "currentFrom", MONTH[0], "currentTo", MONTH[1], "previousFrom", "2035-02-01T00:00:00Z",
                "previousTo", MONTH[0])).contains("INDIE");
    }

    private String stats(String path, String... params) throws Exception {
        MockHttpServletRequestBuilder request = get("/api/v1/tendencias/" + path);
        for (int i = 0; i < params.length; i += 2) request.param(params[i], params[i + 1]);
        MockHttpServletResponse response = mvc.perform(request).andReturn().getResponse();
        String body = response.getContentAsString(StandardCharsets.UTF_8);
        assertThat(response.getStatus()).as(body).isEqualTo(200);
        return body;
    }
}
