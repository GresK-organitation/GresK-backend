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
        JsonNode genre = read("genres/trending", "currentFrom", "2035-03-01T00:00:00Z", "currentTo", "2035-04-01T00:00:00Z",
                "previousFrom", "2035-02-01T00:00:00Z", "previousTo", "2035-03-01T00:00:00Z").at("/0");
        assertThat(genre.get("genre").asText()).isEqualTo("INDIE");
        assertThat(genre.get("growthPercent").asDouble()).isEqualTo(100);
        assertThat(read("artists/top-rated", "minReviews", "1", "limit", "100").findValuesAsText("artistId")).contains(artist.toString());
        assertThat(read("artists/top-rated", "minReviews", "2", "limit", "100").findValuesAsText("artistId")).doesNotContain(artist.toString());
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
}
