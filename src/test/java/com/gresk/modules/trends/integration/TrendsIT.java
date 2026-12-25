package com.gresk.modules.trends.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.support.CommunityIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/** Las clasificaciones leen eventos, reseñas y entradas con SQL propio: aquí se comprueba contra PostgreSQL. Cada test usa un mes sin más datos. */
class TrendsIT extends CommunityIntegrationTest {

    @Test
    void lasClasificacionesDeUnMes() throws Exception {
        UUID artist = artist("Banda");
        UUID event = event(artist, Instant.parse("2035-03-15T20:00:00Z"), 10, 10);
        reviewIn(event, "2035-03-16T10:00:00Z", "PUBLISHED");

        assertThat(month("artists/most-reviewed", "2035-03", "2035-04").at("/0")).isEqualTo(json(
                "{\"artistId\": \"" + artist + "\", \"artistName\": \"Banda\", \"reviewCount\": 1}"));
        assertThat(month("events/most-discussed", "2035-03", "2035-04").at("/0/eventId").asText()).isEqualTo(event.toString());
        assertThat(month("events/highest-sell-through", "2035-03", "2035-04").at("/0/sellThroughPercent").asDouble()).isEqualTo(75);
        JsonNode venue = month("venues/most-visited", "2035-03", "2035-04").at("/0");
        assertThat(venue.get("venueName").asText()).isEqualTo("Sala");
        assertThat(venue.get("attendeeCount").asInt()).isEqualTo(1);
        assertThat(venue.get("eventCount").asInt()).isEqualTo(1);
        JsonNode genre = read("genres/trending", "currentFrom", "2035-03-01T00:00:00Z", "currentTo", "2035-04-01T00:00:00Z",
                "previousFrom", "2035-02-01T00:00:00Z", "previousTo", "2035-03-01T00:00:00Z").at("/0");
        assertThat(genre.get("genre").asText()).isEqualTo("INDIE");
        assertThat(genre.get("growthPercent").asDouble()).isEqualTo(100);
        assertThat(read("artists/top-rated", "minReviews", "1", "limit", "100").findValuesAsText("artistId")).contains(artist.toString());
        assertThat(read("artists/top-rated", "minReviews", "2", "limit", "100").findValuesAsText("artistId")).doesNotContain(artist.toString());
    }

    @Test
    void losAgotadosCuentanYSonLosQueMasSeLlenan() throws Exception {
        UUID soldOut = event(artist("Agotados"), Instant.parse("2035-05-15T20:00:00Z"), 10, 10);
        jdbc.update("UPDATE events SET status = 'SOLD_OUT', available_capacity = 0 WHERE id = ?", soldOut);
        UUID cancelled = event(artist("Cancelados"), Instant.parse("2035-05-15T20:00:00Z"), 10, 10);
        jdbc.update("UPDATE events SET status = 'CANCELLED', available_capacity = 0 WHERE id = ?", cancelled);
        event(artist("A medias"), Instant.parse("2035-05-15T20:00:00Z"), 10, 10);

        JsonNode ranking = month("events/highest-sell-through", "2035-05", "2035-06");

        assertThat(ranking).hasSize(2);
        assertThat(ranking.at("/0/eventId").asText()).isEqualTo(soldOut.toString());
        assertThat(ranking.at("/0/sellThroughPercent").asDouble()).isEqualTo(100);
    }

    @Test
    void lasSalasCuentanTodasLasEntradasVendidasUsadasONo() throws Exception {
        UUID event = event(artist("Banda"), Instant.parse("2035-07-15T20:00:00Z"), 10, 10);
        for (String status : new String[] {"PURCHASED", "USED", "CANCELLED", "PENDING_PAYMENT"}) ticket(event, status);
        UUID other = event(artist("Otra"), Instant.parse("2035-07-20T20:00:00Z"), 10, 10);
        jdbc.update("UPDATE events SET venue_name_snapshot = ' SALA ' WHERE id = ?", other);
        ticket(other, "USED");

        JsonNode venues = month("venues/most-visited", "2035-07", "2035-08");

        assertThat(venues).hasSize(1);
        assertThat(venues.at("/0/attendeeCount").asInt()).isEqualTo(3);
        assertThat(venues.at("/0/eventCount").asInt()).isEqualTo(2);
    }

    @Test
    void unaResenaOcultaNoCuenta_niUnArtistaQueNoQuiereSalir() throws Exception {
        UUID artist = artist("Con una oculta");
        UUID event = event(artist, Instant.parse("2035-09-01T20:00:00Z"), 10, 10);
        reviewIn(event, "2035-09-02T10:00:00Z", "PUBLISHED");
        reviewIn(event, "2035-09-02T10:00:00Z", "HIDDEN");
        UUID invisible = artist("Invisible");
        jdbc.update("INSERT INTO artist_explore_profile (artist_id, visible) VALUES (?, false)", invisible);
        reviewIn(event(invisible, Instant.parse("2035-09-01T20:00:00Z"), 10, 10), "2035-09-02T10:00:00Z", "PUBLISHED");

        JsonNode artists = month("artists/most-reviewed", "2035-09", "2035-10");
        assertThat(artists).hasSize(1);
        assertThat(artists.at("/0/reviewCount").asInt()).isEqualTo(1);
        assertThat(month("events/most-discussed", "2035-09", "2035-10").findValuesAsText("reviewCount")).containsExactly("1", "1");
        assertThat(read("artists/top-rated", "minReviews", "2", "limit", "100").findValuesAsText("artistId")).doesNotContain(artist.toString());
        assertThat(read("artists/top-rated", "minReviews", "1", "limit", "100").findValuesAsText("artistId")).doesNotContain(invisible.toString());
    }

    @Test
    void loQueCaeJustoEnElCambioDePeriodoCuentaUnaSolaVez() throws Exception {
        event(artist("Medianoche"), Instant.parse("2035-12-01T00:00:00Z"), 10, 10);

        assertThat(month("events/highest-sell-through", "2035-11", "2035-12")).isEmpty();
        assertThat(month("events/highest-sell-through", "2035-12", "2036-01")).hasSize(1);
        JsonNode problem = expect(get("/api/v1/tendencias/venues/most-visited").param("from", "2035-12-01T00:00:00Z").param("to", "2035-11-01T00:00:00Z"), 400);
        assertThat(problem.get("code").asText()).isEqualTo("INVALID_PERIOD");
    }

    private JsonNode month(String path, String from, String to) throws Exception {
        return read(path, "from", from + "-01T00:00:00Z", "to", to + "-01T00:00:00Z");
    }

    private JsonNode read(String path, String... params) throws Exception {
        MockHttpServletRequestBuilder request = get("/api/v1/tendencias/" + path);
        for (int i = 0; i < params.length; i += 2) request.param(params[i], params[i + 1]);
        return expect(request, 200);
    }

    private static JsonNode json(String text) throws Exception {
        return new ObjectMapper().readTree(text);
    }

    private void reviewIn(UUID event, String createdAt, String status) {
        UUID user = user("Madrid");
        review(user, event, true);
        jdbc.update("UPDATE reviews SET created_at = ?::timestamptz, status = ? WHERE user_id = ?", createdAt, status, user);
    }

    private void ticket(UUID event, String status) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO tickets (id, user_id, event_id, qr_code, status, purchased_at, price_paid) VALUES (?, ?, ?, ?, ?, now(), 20)",
                id, user("Madrid"), event, id.toString(), status);
    }
}
