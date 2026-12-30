package com.gresk.modules.setlist.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.stream.IntStream;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** Proponer, votar y confirmar contra PostgreSQL, también a la vez. */
class SetlistVotingIT extends AbstractIntegrationTest {

    private static final UUID PROMOTER = UUID.fromString("11111111-1111-1111-1111-111111111101");
    private static final UUID OTHER = UUID.fromString("11111111-1111-1111-1111-111111111102");

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;
    @Autowired private JdbcTemplate jdbc;
    private String setlist;

    @BeforeEach
    void concierto() {
        UUID event = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO events (id, title, promoter_id, status, event_date, amount, currency, total_capacity, available_capacity)
                VALUES (?, 'Bolo', ?, 'PUBLISHED', now(), 20, 'EUR', 100, 50)""", event, PROMOTER);
        setlist = "/api/v1/setlists/events/" + event;
    }

    @Test
    @DisplayName("Se propone, se vota y la cierra solo la promotora del concierto")
    void deLaPropuestaAlSetlistDefinitivo() throws Exception {
        UUID fan = user();
        expect(propose(fan, "Una"), 201);
        String second = expect(propose(fan, "Dos"), 201).at("/songs/1/songId").asText();
        assertThat(expect(vote(fan, second), 200).at("/songs/0/track").asText()).isEqualTo("Dos");
        assertThat(expect(vote(fan, second), 409).get("code").asText()).isEqualTo("SONG_ALREADY_UPVOTED");

        assertThat(expect(post(setlist + "/confirm").with(promoter(OTHER)), 404).get("code").asText()).isEqualTo("EVENT_NOT_FOUND");
        expect(post(setlist + "/confirm").with(promoter(PROMOTER)), 200);
        JsonNode closed = expect(get(setlist).with(fan(fan)), 200);
        assertThat(closed.get("status").asText()).isEqualTo("CONFIRMED");
        assertThat(closed.at("/songs/0/upvotes").asInt()).isEqualTo(1);
        expect(propose(fan, "Tres"), 422);
    }

    @Test
    void proponerParaUnEventoQueNoExiste_404() throws Exception {
        setlist = "/api/v1/setlists/events/" + UUID.randomUUID();
        expect(propose(user(), "Una"), 404);
    }

    @Test
    @DisplayName("Propuestas y votos a la vez: no se pierde ninguno, tampoco al abrir el setlist")
    void todosALaVez() throws Exception {
        List<UUID> fans = IntStream.range(0, 10).mapToObj(i -> user()).toList();
        assertThat(Concurrently.run(fans.stream().map(fan -> statusOf(propose(fan, "Canción de " + fan))).toList())).containsOnly(201);
        JsonNode songs = expect(get(setlist).with(fan(fans.getFirst())), 200).get("songs");
        assertThat(songs).hasSize(10);

        String song = songs.at("/4/songId").asText();
        assertThat(Concurrently.run(fans.stream().map(fan -> statusOf(vote(fan, song))).toList())).containsOnly(200);
        JsonNode first = expect(get(setlist).with(fan(fans.getFirst())), 200).at("/songs/0");
        assertThat(first.get("songId").asText()).isEqualTo(song);
        assertThat(first.get("upvotes").asInt()).isEqualTo(10);
    }

    private UUID user() {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO accounts (id, email, password_hash, status) VALUES (?, ?, 'x', 'ACTIVE')", id, id + "@example.com");
        jdbc.update("INSERT INTO users (id, account_id, email, name, city) VALUES (?, ?, ?, 'Persona', 'Madrid')", id, id, id + "@example.com");
        return id;
    }

    private RequestBuilder propose(UUID fan, String track) {
        return post(setlist + "/songs").with(fan(fan)).contentType("application/json")
                .content("{\"artist\": \"Mourn\", \"track\": \"" + track + "\"}");
    }

    private RequestBuilder vote(UUID fan, String song) {
        return post(setlist + "/songs/" + song + "/upvotes").with(fan(fan));
    }

    private Callable<Integer> statusOf(RequestBuilder request) {
        return () -> mvc.perform(request).andReturn().getResponse().getStatus();
    }

    private JsonNode expect(RequestBuilder request, int status) throws Exception {
        MockHttpServletResponse response = mvc.perform(request).andReturn().getResponse();
        String body = response.getContentAsString(StandardCharsets.UTF_8);
        assertThat(response.getStatus()).as(body).isEqualTo(status);
        return mapper.readTree(body);
    }
}
