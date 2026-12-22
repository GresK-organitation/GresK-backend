package com.gresk.modules.event.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventCatalogApi;
import com.gresk.modules.event.api.EventRatingApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.event.api.UpcomingEventView;
import com.gresk.modules.event.application.port.in.ApplyFlashDealsUseCase;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.support.TransactionTemplate;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static com.gresk.support.Callers.json;
import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/** De la ficha a la venta y sus búsquedas, contra PostgreSQL. */
class EventLifecycleIT extends AbstractIntegrationTest {

    /** Promotoras de los datos de prueba (V9). */
    private static final UUID PROMOTER = UUID.fromString("11111111-1111-1111-1111-111111111101");
    private static final UUID OTHER = UUID.fromString("11111111-1111-1111-1111-111111111102");
    private static final String EVENTS = "/api/v1/events";

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private EventApi events;
    @Autowired private EventCatalogApi catalog;
    @Autowired private EventRatingApi ratings;
    @Autowired private ArtistApi artists;
    @Autowired private ApplyFlashDealsUseCase flashDeals;
    @Autowired private TransactionTemplate transaction;

    @Test
    @DisplayName("Un borrador se publica, se encuentra por género, texto y artista, y se rebaja")
    void delBorradorALaVenta() throws Exception {
        String name = "Banda " + UUID.randomUUID();
        UUID artist = artist(name);
        String title = "Bolo " + UUID.randomUUID();
        String id = create(title, 30, artist);

        assertThat(search("q", title).get("total").asInt()).isZero();
        expect(get(EVENTS + "/" + id), 404);
        expect(put(EVENTS + "/" + id + "/publish").with(promoter(OTHER)), 404);
        expect(put(EVENTS + "/" + id + "/publish").with(promoter(PROMOTER)), 200);
        expect(put(EVENTS + "/" + id + "/publish").with(promoter(PROMOTER)), 422);

        for (String[] filter : new String[][]{{"q", title}, {"q", name}, {"artistName", name}}) {
            assertThat(search(filter).at("/content/0/id").asText()).as(filter[0]).isEqualTo(id);
        }
        assertThat(search("q", title, "genre", "INDIE", "minPrice", "10", "maxPrice", "20", "dateFrom", "2027-01-01T00:00:00Z",
                "city", "Barcelona").get("total").asInt()).isEqualTo(1);
        assertThat(search("q", title, "genre", "JAZZ").get("total").asInt()).isZero();
        assertThat(jdbc.queryForObject("SELECT events_played FROM artists WHERE id = ?", Integer.class, artist)).isEqualTo(1);

        JsonNode reduced = expect(put(EVENTS + "/" + id + "/discount").with(promoter(PROMOTER))
                .contentType(MediaType.APPLICATION_JSON).content("{\"price\": 9}"), 200);
        assertThat(reduced.get("discountedAmount").decimalValue()).isEqualByComparingTo("9");
        JsonNode back = expect(delete(EVENTS + "/" + id + "/discount").with(promoter(PROMOTER)), 200);
        assertThat(back.get("discountedAmount").isNull()).isTrue();
        assertThat(back.at("/artists/0/name").asText()).isEqualTo(name);
    }

    @Test
    @DisplayName("Ampliar el aforo de un evento agotado lo devuelve a la venta")
    void ampliarAforo() throws Exception {
        String id = create("Agotado", 5, null);
        jdbc.update("UPDATE events SET status = 'SOLD_OUT', available_capacity = 0 WHERE id = ?::uuid", id);

        JsonNode bigger = expect(update(id, "{\"totalCapacity\": 8}"), 200);
        assertThat(bigger.get("status").asText()).isEqualTo("PUBLISHED");
        assertThat(bigger.get("availableCapacity").asInt()).isEqualTo(3);
        assertThat(bigger.get("title").asText()).isEqualTo("Agotado");
        assertThat(expect(update(id, "{\"totalCapacity\": 4}"), 422).get("code").asText()).isEqualTo("CAPACITY_BELOW_SOLD");
    }

    @Test
    @DisplayName("Un concierto anterior al catálogo, sin id de sala, enseña su sala y la conserva al editarlo")
    void salaAnteriorAlCatalogo() throws Exception {
        String id = create("Antiguo", 5, null);
        jdbc.update("UPDATE events SET status = 'PUBLISHED', venue_id = NULL WHERE id = ?::uuid", id);

        JsonNode edited = expect(update(id, "{\"title\": \"Editado\"}"), 200);
        assertThat(edited.get("venueId").isNull()).isTrue();
        assertThat(edited.get("venue").asText()).isEqualTo("Sala");
        assertThat(jdbc.queryForMap("SELECT title, venue_name_snapshot, venue_city_snapshot FROM events WHERE id = ?::uuid", id))
                .containsAllEntriesOf(java.util.Map.of("title", "Editado", "venue_name_snapshot", "Sala", "venue_city_snapshot", "Barcelona"));
    }

    @Test
    @DisplayName("El job activa la rebaja preparada y luego la termina")
    void rebajasProgramadas() throws Exception {
        String id = create("Rebaja", 5, null);
        expect(put(EVENTS + "/" + id + "/publish").with(promoter(PROMOTER)), 200);
        jdbc.update("""
                UPDATE events SET event_date = now() + interval '10 hours', flash_deal_enabled = true, flash_deal_applied = false,
                       flash_deal_hours_threshold = 24, flash_deal_discount_percent = 50, flash_deal_duration_hours = 2
                WHERE id = ?::uuid""", id);

        flashDeals.execute();
        assertThat(expect(get(EVENTS + "/" + id), 200).get("discountedAmount").decimalValue()).isEqualByComparingTo("9");
        assertThat(expect(get(EVENTS + "/last-minute").param("size", "100"), 200).findValuesAsText("id")).contains(id);

        jdbc.update("UPDATE events SET flash_deal_ends_at = now() - interval '1 minute' WHERE id = ?::uuid", id);
        flashDeals.execute();
        assertThat(expect(get(EVENTS + "/" + id), 200).get("flashDealEnabled").asBoolean()).isFalse();
    }

    @Test
    @DisplayName("Los conciertos de un artista: el próximo, los pasados y los que han terminado")
    void conciertosDeUnArtista() throws Exception {
        UUID artist = artist("Artista " + UUID.randomUUID());
        assertThat(catalog.hasEvents(artist)).isFalse();
        String next = create("Próximo", 5, artist);
        String past = create("Pasado", 5, artist);
        String finished = create("Terminado", 5, artist);
        jdbc.update("UPDATE events SET status = 'PUBLISHED' WHERE id IN (?::uuid, ?::uuid)", next, past);
        jdbc.update("UPDATE events SET event_date = now() - interval '2 days' WHERE id = ?::uuid", past);
        jdbc.update("UPDATE events SET event_date = now() - interval '9 days', status = 'FINISHED' WHERE id = ?::uuid", finished);

        assertThat(catalog.hasEvents(artist)).isTrue();
        assertThat(catalog.findNextOfArtist(artist)).get().extracting(EventView::title).isEqualTo("Próximo");
        assertThat(catalog.findPastOfArtist(artist, 5)).extracting(EventView::title).containsExactly("Pasado", "Terminado");
        assertThat(catalog.findFinishedOfArtist(artist, 5)).extracting(EventView::title).containsExactly("Terminado");
        assertThat(events.findAll(List.of(UUID.fromString(next), UUID.fromString(past)))).hasSize(2);
        assertThat(catalog.findArtistsPlaying(List.of(artist), "Barcelona", Instant.now(), Instant.now().plus(Duration.ofDays(900))))
                .containsExactly(artist);
        assertThat(catalog.findUpcoming("Barcelona", Set.of(MusicGenre.INDIE), 100)).extracting(UpcomingEventView::title).contains("Próximo");
    }

    @Test
    @DisplayName("Dos valoraciones a la vez cuentan las dos, en el evento y en el artista")
    void valoracionesSimultaneas() throws Exception {
        UUID artist = artist("Valorada " + UUID.randomUUID());
        UUID event = UUID.fromString(create("Valorado", 5, artist));
        List<Integer> scores = List.of(1, 2, 3, 4, 5, 5, 4, 4);
        try (var pool = Executors.newFixedThreadPool(scores.size())) {
            List<Future<?>> done = new ArrayList<>();
            for (int score : scores) {
                done.add(pool.submit(() -> transaction.executeWithoutResult(status -> {
                    ratings.addRating(event, new EventRatingApi.Scores(score, score, score, score, score, score));
                    artists.updateRating(artist, () -> events.get(event).ratings().artist());
                })));
            }
            for (Future<?> future : done) future.get();
        }
        assertThat(events.get(event).ratings().count()).isEqualTo(8);
        assertThat(events.get(event).ratings().overall()).isCloseTo(3.5, within(0.0001));
        assertThat(jdbc.queryForObject("SELECT avg_rating FROM artists WHERE id = ?", Double.class, artist)).isCloseTo(3.5, within(0.01));
    }

    @Test
    @DisplayName("El calendario incluye los dos días y solo mis eventos")
    void calendario() throws Exception {
        String id = create("Calendario", 5, null);
        jdbc.update("UPDATE events SET event_date = '2031-05-31T23:30:00Z' WHERE id = ?::uuid", id);

        JsonNode mine = expect(get(EVENTS + "/calendar").param("from", "2031-05-31").param("to", "2031-05-31").with(promoter(PROMOTER)), 200);
        assertThat(mine.at("/events/0/id").asText()).isEqualTo(id);
        assertThat(expect(get(EVENTS + "/calendar").param("from", "2031-05-01").param("to", "2031-05-31").with(promoter(OTHER)), 200)
                .get("totalCount").asInt()).isZero();
        assertThat(expect(get(EVENTS + "/calendar/heatmap").param("year", "2031").param("month", "5").with(promoter(PROMOTER)), 200)
                .at("/days/30/eventCount").asInt()).isEqualTo(1);
    }

    // ── Datos y peticiones ───────────────────────────────────────────────────

    private UUID artist(String name) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO artists (id, promoter_id, name, origin, contact) VALUES (?, ?, ?, 'Barcelona', 'a@test.com')", id, PROMOTER, name);
        return id;
    }

    private String create(String title, int capacity, UUID artist) throws Exception {
        UUID venue = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO venues (id, created_by_promoter_id, name, address_street, address_city, address_country)
                VALUES (?, ?, 'Sala', 'Carrer 1', 'Barcelona', 'España')""", venue, PROMOTER);
        String body = """
                {"title": "%s", "genres": ["INDIE"], "price": 18, "currency": "EUR", "totalCapacity": %d,
                 "eventDate": "2027-03-12T20:30:00Z", "venueId": "%s", "artistIds": [%s]}"""
                .formatted(title, capacity, venue, artist != null ? "\"" + artist + "\"" : "");
        return expect(multipart(EVENTS).file(json("data", body)).with(promoter(PROMOTER)), 201).get("id").asText();
    }

    private static MockHttpServletRequestBuilder update(String id, String body) {
        return multipart(HttpMethod.PUT, EVENTS + "/" + id).file(json("data", body)).with(promoter(PROMOTER));
    }

    private JsonNode search(String... filters) throws Exception {
        MockHttpServletRequestBuilder request = get(EVENTS);
        for (int i = 0; i < filters.length; i += 2) request.param(filters[i], filters[i + 1]);
        return expect(request, 200);
    }

    private JsonNode expect(RequestBuilder request, int status) throws Exception {
        MockHttpServletResponse response = mvc.perform(request).andReturn().getResponse();
        String body = response.getContentAsString(StandardCharsets.UTF_8);
        assertThat(response.getStatus()).as(body).isEqualTo(status);
        return mapper.readTree(body);
    }
}
