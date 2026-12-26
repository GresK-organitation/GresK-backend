package com.gresk.modules.review.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.modules.review.api.ReviewApi;
import com.gresk.support.AbstractIntegrationTest;
import com.gresk.support.Concurrently;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;

import static com.gresk.support.Callers.fan;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/** Valorar, corregir y dar «me gusta» contra PostgreSQL, también a la vez. */
class ReviewLifecycleIT extends AbstractIntegrationTest {

    private static final UUID PROMOTER = UUID.fromString("11111111-1111-1111-1111-111111111101");
    private static final String REVIEWS = "/api/v1/reviews";

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private ReviewApi reviews;
    private UUID artist;
    private UUID event;

    @BeforeEach
    void concierto() {
        artist = UUID.randomUUID();
        event = UUID.randomUUID();
        jdbc.update("INSERT INTO artists (id, promoter_id, name, origin, contact) VALUES (?, ?, 'Banda', 'Barcelona', 'a@test.com')", artist, PROMOTER);
        jdbc.update("""
                INSERT INTO events (id, title, promoter_id, status, event_date, amount, currency, total_capacity, available_capacity)
                VALUES (?, 'Bolo', ?, 'PUBLISHED', now() - interval '1 day', 20, 'EUR', 100, 50)""", event, PROMOTER);
        jdbc.update("INSERT INTO event_artists (event_id, artist_id, position) VALUES (?, ?, 0)", event, artist);
    }

    @Test
    @DisplayName("Solo las reseñas verificadas mueven la media del evento; corregirlas la recalcula")
    void deLaResenaALaMedia() throws Exception {
        UUID ana = user();
        UUID berta = user();
        String id = expect(submit(ana, ticket(ana, "USED"), 4), 201).get("reviewId").asText();
        unverifiedReview(berta, 1);
        assertThat(eventAverage()).isEqualTo(4);

        expect(put(REVIEWS + "/" + id).with(fan(ana)).contentType("application/json").content("{" + scores(2) + "}"), 200);
        assertThat(eventAverage()).isEqualTo(2);
        assertThat(count("SELECT loyalty_points FROM users WHERE id = ?", ana)).isEqualTo(50);

        expect(put(REVIEWS + "/" + id).with(fan(berta)).contentType("application/json").content("{" + scores(5) + "}"), 404);
        assertThat(reviews.getArtistRatings(artist).reviewCount()).isEqualTo(1);
        assertThat(reviews.getArtistRatings(artist).avgArtist()).isEqualTo(2);
        assertThat(jdbc.queryForObject("SELECT avg_rating FROM artists WHERE id = ?", Double.class, artist)).isEqualTo(2);
        assertThat(reviews.getArtistRatings(UUID.randomUUID()).reviewCount()).isZero();
        assertThat(reviews.getEventRatings(List.of(event, UUID.randomUUID()))).containsOnlyKeys(event);
        assertThat(reviews.exists(UUID.fromString(id))).isTrue();
    }

    @Test
    @DisplayName("Con la entrada sin escanear, cancelada, de otra persona o ya valorada no se puede")
    void entradasQueNoValen() throws Exception {
        UUID ana = user();
        UUID used = ticket(ana, "USED");
        assertThat(expect(submit(ana, ticket(ana, "CANCELLED"), 4), 404).get("code").asText()).isEqualTo("REVIEW_TICKET_NOT_FOUND");
        assertThat(expect(submit(user(), used, 4), 404).get("code").asText()).isEqualTo("REVIEW_TICKET_NOT_FOUND");
        UUID berta = user();
        assertThat(expect(submit(berta, ticket(berta, "PURCHASED"), 4), 422).get("code").asText()).isEqualTo("REVIEW_TICKET_NOT_SCANNED");
        expect(submit(ana, used, 4), 201);
        assertThat(expect(submit(ana, used, 4), 409).get("code").asText()).isEqualTo("REVIEW_ALREADY_EXISTS");
    }

    @Test
    @DisplayName("Diez personas valoran a la vez y cuentan las diez, en el evento y en el artista")
    void valoracionesSimultaneas() throws Exception {
        List<Callable<Integer>> actions = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            UUID user = user();
            RequestBuilder request = submit(user, ticket(user, "USED"), i % 5 + 1);
            actions.add(() -> mvc.perform(request).andReturn().getResponse().getStatus());
        }
        assertThat(Concurrently.run(actions)).containsOnly(201);
        assertThat(eventAverage()).isCloseTo(3, within(0.0001));
        assertThat(jdbc.queryForObject("SELECT avg_rating FROM artists WHERE id = ?", Double.class, artist)).isCloseTo(3, within(0.01));
    }

    @Test
    @DisplayName("La misma entrada enviada varias veces a la vez da una sola reseña y suma los puntos una vez")
    void dobleEnvio() throws Exception {
        UUID ana = user();
        UUID ticket = ticket(ana, "USED");
        List<Integer> statuses = Concurrently.run(Collections.nCopies(6,
                () -> mvc.perform(submit(ana, ticket, 5)).andReturn().getResponse().getStatus()));
        assertThat(statuses).filteredOn(status -> status == 201).hasSize(1);
        assertThat(statuses).filteredOn(status -> status == 409).hasSize(5);
        assertThat(count("SELECT loyalty_points FROM users WHERE id = ?", ana)).isEqualTo(50);
    }

    @Test
    @DisplayName("Muchos «me gusta» a la vez se guardan todos")
    void meGustaSimultaneos() throws Exception {
        UUID ana = user();
        String id = expect(submit(ana, ticket(ana, "USED"), 5), 201).get("reviewId").asText();
        List<Callable<Integer>> actions = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            UUID fan = user();
            actions.add(() -> mvc.perform(post(REVIEWS + "/" + id + "/likes").with(fan(fan))).andReturn().getResponse().getStatus());
        }
        assertThat(Concurrently.run(actions)).containsOnly(200);

        expect(post(REVIEWS + "/" + id + "/likes").with(fan(ana)), 200);
        expect(post(REVIEWS + "/" + id + "/likes").with(fan(ana)), 409);
        assertThat(expect(delete(REVIEWS + "/" + id + "/likes").with(fan(ana)), 200).get("likeCount").asInt()).isEqualTo(10);
    }

    @Test
    @DisplayName("Las listas: del evento, mías, de quien sigo y los conciertos a los que he ido")
    void listas() throws Exception {
        UUID ana = user();
        UUID berta = user();
        expect(submit(ana, ticket(ana, "USED"), 4), 201);
        ticket(berta, "USED");
        UUID outside = user();
        ticket(outside, "PURCHASED");
        jdbc.update("INSERT INTO user_follows (follower_id, followee_id) VALUES (?, ?)", berta, ana);

        assertThat(expect(get(REVIEWS + "/events/" + event).with(fan(berta)), 200).at("/content/0/authorName").asText()).isEqualTo("Persona");
        assertThat(expect(get(REVIEWS + "/users/me").with(fan(ana)), 200).get("total").asInt()).isEqualTo(1);
        assertThat(expect(get(REVIEWS + "/following").with(fan(berta)), 200).at("/content/0/eventTitle").asText()).isEqualTo("Bolo");
        assertThat(expect(get(REVIEWS + "/following").with(fan(ana)), 200).get("total").asInt()).isZero();
        assertThat(expect(get("/api/v1/users/me/events").with(fan(ana)), 200).at("/content/0/pending").asBoolean()).isFalse();
        JsonNode pending = expect(get("/api/v1/users/me/events").with(fan(berta)), 200).at("/content/0");
        assertThat(pending.get("pending").asBoolean()).isTrue();
        assertThat(expect(get("/api/v1/users/me/events").with(fan(outside)), 200).at("/content/0/pending").asBoolean()).isFalse();
        assertThat(pending.get("communityAvgRating").asDouble()).isEqualTo(4);
    }

    // ── Datos y peticiones ───────────────────────────────────────────────────

    private UUID user() {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO accounts (id, email, password_hash, status) VALUES (?, ?, 'x', 'ACTIVE')", id, id + "@example.com");
        jdbc.update("INSERT INTO users (id, account_id, email, name, city) VALUES (?, ?, ?, 'Persona', 'Madrid')", id, id, id + "@example.com");
        return id;
    }

    private UUID ticket(UUID user, String status) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO tickets (id, user_id, event_id, qr_code, status, purchased_at, price_paid) VALUES (?, ?, ?, ?, ?, now(), 20)",
                id, user, event, id.toString(), status);
        return id;
    }

    /** Como las que se podían escribir antes sin haber entrado. */
    private void unverifiedReview(UUID user, int score) {
        jdbc.update("""
                INSERT INTO reviews (id, user_id, event_id, ticket_id, attendance_verification, artist_rating, sound_rating, ambience_rating,
                                     venue_rating, setlist_rating, overall_rating, points_awarded, status, created_at, updated_at)
                VALUES (?, ?, ?, ?, 'UNVERIFIED', ?, ?, ?, ?, ?, ?, 50, 'PUBLISHED', now(), now())""", UUID.randomUUID(), user, event,
                ticket(user, "PURCHASED"), score, score, score, score, score, score);
    }

    private double eventAverage() throws Exception {
        return expect(get(REVIEWS + "/events/" + event + "/stats").with(fan(UUID.randomUUID())), 200).get("avgOverallRating").asDouble();
    }

    private int count(String sql, Object... args) {
        return jdbc.queryForObject(sql, Integer.class, args);
    }

    private static String scores(int score) {
        return "\"artistRating\": %1$d, \"soundRating\": %1$d, \"ambienceRating\": %1$d, \"venueRating\": %1$d, \"setlistRating\": %1$d".formatted(score);
    }

    private RequestBuilder submit(UUID user, UUID ticket, int score) {
        return post(REVIEWS).with(fan(user)).contentType("application/json")
                .content("{\"ticketId\": \"" + ticket + "\", \"eventId\": \"" + event + "\", " + scores(score) + "}");
    }

    private JsonNode expect(RequestBuilder request, int status) throws Exception {
        MockHttpServletResponse response = mvc.perform(request).andReturn().getResponse();
        String body = response.getContentAsString(StandardCharsets.UTF_8);
        assertThat(response.getStatus()).as(body).isEqualTo(status);
        return mapper.readTree(body);
    }
}
