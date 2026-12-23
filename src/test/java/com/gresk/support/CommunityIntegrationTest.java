package com.gresk.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;

import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.Callable;

import static org.assertj.core.api.Assertions.assertThat;

/** Artistas, conciertos, fans y reseñas para los tests de integración de los módulos que leen la actividad de la comunidad. */
public abstract class CommunityIntegrationTest extends AbstractIntegrationTest {

    protected static final UUID PROMOTER = UUID.fromString("11111111-1111-1111-1111-111111111101");

    @Autowired protected JdbcTemplate jdbc;
    @Autowired protected MockMvc mvc;
    @Autowired private ObjectMapper mapper;

    protected UUID artist(String name) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO artists (id, promoter_id, name, origin, contact) VALUES (?, ?, ?, 'Barcelona', 'a@test.com')", id, PROMOTER, name);
        jdbc.update("INSERT INTO artist_genres (artist_id, genre) VALUES (?, 'INDIE')", id);
        return id;
    }

    /** Otra promotora, sin nada suyo todavía. */
    protected UUID newPromoter() {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO accounts (id, email, password_hash, status) VALUES (?, ?, 'x', 'ACTIVE')", id, id + "@example.com");
        jdbc.update("INSERT INTO promoters (id, account_id, email, name, street, city, country) VALUES (?, ?, ?, 'Promotora', 'Calle 1', 'Girona', 'España')",
                id, id, id + "@example.com");
        return id;
    }

    protected void profile(UUID artist, String sizeTier, double score) {
        jdbc.update("""
                INSERT INTO artist_discovery_profile (id, artist_id, size_tier, gresk_score, first_discovered_at, calculated_at)
                VALUES (?, ?, ?, ?, now(), now())""", UUID.randomUUID(), artist, sizeTier, score);
    }

    protected UUID user(String city) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO accounts (id, email, password_hash, status) VALUES (?, ?, 'x', 'ACTIVE')", id, id + "@example.com");
        jdbc.update("INSERT INTO users (id, account_id, email, name, city) VALUES (?, ?, ?, 'Persona', ?)", id, id, id + "@example.com", city);
        return id;
    }

    /** Un concierto de 20 € en la sala indicada. */
    protected UUID event(UUID artist, Instant date, double lat, double lng) {
        UUID event = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO events (id, title, promoter_id, status, event_date, amount, currency, total_capacity, available_capacity,
                                    venue_name_snapshot, venue_city_snapshot, venue_latitude_snapshot, venue_longitude_snapshot)
                VALUES (?, 'Bolo', ?, 'PUBLISHED', ?, 20, 'EUR', 100, 25, 'Sala', 'Girona', ?, ?)""", event, PROMOTER, Timestamp.from(date), lat, lng);
        jdbc.update("INSERT INTO event_artists (event_id, artist_id, position) VALUES (?, ?, 0)", event, artist);
        jdbc.update("INSERT INTO event_genres (event_id, genre) VALUES (?, 'INDIE')", event);
        return event;
    }

    protected void review(UUID user, UUID event, boolean verified) {
        UUID ticket = UUID.randomUUID();
        jdbc.update("INSERT INTO tickets (id, user_id, event_id, qr_code, status, purchased_at, price_paid) VALUES (?, ?, ?, ?, 'USED', now(), 20)",
                ticket, user, event, ticket.toString());
        jdbc.update("""
                INSERT INTO reviews (id, user_id, event_id, ticket_id, artist_rating, sound_rating, ambience_rating, venue_rating,
                                     setlist_rating, overall_rating, attendance_verification, created_at, updated_at)
                VALUES (?, ?, ?, ?, 5, 5, 5, 5, 5, 4, ?, now(), now())""",
                UUID.randomUUID(), user, event, ticket, verified ? "TICKET_VERIFIED" : "UNVERIFIED");
    }

    protected Callable<Integer> statusOf(RequestBuilder request) {
        return () -> mvc.perform(request).andReturn().getResponse().getStatus();
    }

    protected JsonNode expect(RequestBuilder request, int status) throws Exception {
        MockHttpServletResponse response = mvc.perform(request).andReturn().getResponse();
        String body = response.getContentAsString(StandardCharsets.UTF_8);
        assertThat(response.getStatus()).as(body).isEqualTo(status);
        return mapper.readTree(body);
    }
}
