package com.gresk.modules.discovery.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.support.CommunityIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/** La búsqueda de artistas y su ficha, que cruzan con SQL propio tablas de varios módulos. */
class DiscoverySearchIT extends CommunityIntegrationTest {

    private static final UUID FAN = UUID.randomUUID();

    /** Va en el nombre de los artistas de cada test, para no ver los de otros. */
    private String tag;

    @BeforeEach
    void etiqueta() {
        tag = "t" + UUID.randomUUID().toString().substring(0, 8);
    }

    @Test
    @DisplayName("Ordena por GresK Score y un artista sin perfil calculado sale como NO_SPOTIFY con nota 0")
    void orden() throws Exception {
        UUID best = artist("Alta " + tag);
        profile(best, "MICRO", 8.5);
        UUID withoutProfile = artist("Sin perfil " + tag);

        JsonNode page = expect(search(), 200);
        assertThat(page.at("/content/0/artistId").asText()).isEqualTo(best.toString());
        assertThat(page.at("/content/0/greskScore").asDouble()).isEqualTo(8.5);
        assertThat(page.at("/content/0/genres/0").asText()).isEqualTo("INDIE");
        assertThat(page.at("/content/1/artistId").asText()).isEqualTo(withoutProfile.toString());
        assertThat(page.at("/content/1/sizeTier").asText()).isEqualTo("NO_SPOTIFY");
        assertThat(page.at("/content/1/city").asText()).isEqualTo("Barcelona");
    }

    @Test
    @DisplayName("Cada filtro deja fuera a quien no lo cumple")
    void filtros() throws Exception {
        UUID micro = artist("Uno " + tag);
        profile(micro, "MICRO", 5);
        profile(artist("Dos " + tag), "GROWING", 6);
        event(micro, Instant.now().plus(Duration.ofDays(2)), 41.4, 2.1);
        jdbc.update("UPDATE artist_discovery_profile SET has_upcoming_events = true, next_event_date = current_date + 2, next_event_city = 'Girona', gresk_review_count = 1, musicbrainz_id = 'mb' WHERE artist_id = ?", micro);
        jdbc.update("INSERT INTO artist_demand_signals (id, artist_id, user_id, city, city_slug, first_raised_at) VALUES (?, ?, ?, 'Málaga', 'malaga', now())",
                UUID.randomUUID(), micro, user("Málaga"));

        assertOnly(micro, search().param("sizeTiers", "MICRO", "SMALL"));
        assertOnly(micro, search().param("liveFilter", "THIS_WEEK"));
        assertOnly(micro, search().param("liveFilter", "THIS_MONTH"));
        assertOnly(micro, search().param("liveFilter", "EVER"));
        assertOnly(micro, search().param("liveFilter", "IN_MY_CITY").param("myCity", "girona"));
        assertOnly(micro, search().param("onlyWithReviews", "true"));
        assertOnly(micro, search().param("onlyWithMusicBrainz", "true"));
        assertOnly(micro, search().param("onlyWithDemandInMyCity", "true").param("myCity", "Málaga"));
        assertThat(expect(search().param("genres", "INDIE").param("city", "barcelona"), 200).get("content")).hasSize(2);
        assertThat(expect(search().param("excludeGenres", "INDIE"), 200).get("content")).isEmpty();
        assertThat(expect(search().param("genres", "JAZZ"), 200).get("content")).isEmpty();
    }

    @Test
    void cadaOrdenRespondeYPagina() throws Exception {
        for (int i = 0; i < 3; i++) artist(i + " " + tag);
        for (String sort : new String[]{"GRESK_SCORE", "SMALLEST", "MOST_RECENT", "EARLIEST_DISCOVERY", "FEED"}) {
            JsonNode page = expect(search().param("sort", sort).param("size", "2").param("page", "1"), 200);
            assertThat(page.get("content")).as(sort).hasSize(1);
            assertThat(page.get("total").asInt()).isEqualTo(3);
        }
    }

    @Test
    void quienSeOcultaDeExploraNoSale() throws Exception {
        UUID hidden = artist("Oculto " + tag);
        jdbc.update("INSERT INTO artist_explore_profile (artist_id, visible) VALUES (?, false)", hidden);
        assertThat(expect(search(), 200).get("content")).isEmpty();
    }

    @Test
    @DisplayName("La ficha junta catálogo, perfil, próximo concierto, valoraciones y conciertos pasados")
    void ficha() throws Exception {
        UUID artist = artist("Ficha " + tag);
        profile(artist, "SMALL", 7);
        event(artist, Instant.now().plus(Duration.ofDays(3)), 41.4, 2.1);
        UUID past = event(artist, Instant.now().minus(Duration.ofDays(3)), 41.4, 2.1);
        review(user("Madrid"), past, true);

        JsonNode detail = expect(detail(artist), 200);
        assertThat(detail.get("sizeTier").asText()).isEqualTo("SMALL");
        assertThat(detail.at("/nextEvent/city").asText()).isEqualTo("Girona");
        assertThat(detail.at("/ratingBreakdown/reviewCount").asInt()).isEqualTo(1);
        assertThat(detail.at("/pastEvents/0/eventId").asText()).isEqualTo(past.toString());
        assertThat(detail.at("/pastEvents/0/avgOverallRating").asDouble()).isEqualTo(4.0);
        assertThat(detail.has("bandcampUrl")).isTrue();
    }

    @Test
    void fichaSinPerfilNiConciertosYFichaQueNoExiste() throws Exception {
        JsonNode detail = expect(detail(artist("Nuevo " + tag)), 200);
        assertThat(detail.get("sizeTier").asText()).isEqualTo("NO_SPOTIFY");
        assertThat(detail.get("nextEvent").isNull()).isTrue();
        assertThat(expect(detail(UUID.randomUUID()), 404).get("code").asText()).isEqualTo("ARTIST_NOT_FOUND");
    }

    private void assertOnly(UUID artist, MockHttpServletRequestBuilder request) throws Exception {
        JsonNode items = expect(request, 200).get("content");
        assertThat(items).hasSize(1);
        assertThat(items.at("/0/artistId").asText()).isEqualTo(artist.toString());
    }

    private MockHttpServletRequestBuilder search() {
        return get("/api/v1/discovery/artists").with(fan(FAN)).param("name", tag);
    }

    private MockHttpServletRequestBuilder detail(UUID artist) {
        return get("/api/v1/discovery/artists/" + artist).with(fan(FAN));
    }
}
