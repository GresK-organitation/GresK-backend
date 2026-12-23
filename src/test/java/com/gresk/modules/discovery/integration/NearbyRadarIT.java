package com.gresk.modules.discovery.integration;

import com.gresk.support.CommunityIntegrationTest;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.gresk.support.Callers.fan;
import static com.gresk.support.ExternalServices.HTTP;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/** El radar de conciertos cercanos: SQL propio sobre los eventos y la canción de Spotify de cada artista. */
class NearbyRadarIT extends CommunityIntegrationTest {

    private static final Instant TOMORROW = Instant.now().plus(Duration.ofHours(20));

    @Test
    @DisplayName("Filtra por distancia, género y precio")
    void filtros() throws Exception {
        UUID near = event(artist("Banda"), TOMORROW, 20.0, 20.001);
        event(artist("Lejos"), TOMORROW, 20.0, 20.5);

        JsonNode radar = expect(radar(20, 20), 200);
        assertThat(radar.get("filtersWereWidened").asBoolean()).isFalse();
        assertThat(radar.get("results")).hasSize(1);
        JsonNode result = radar.at("/results/0");
        assertThat(result.get("eventId").asText()).isEqualTo(near.toString());
        assertThat(result.get("artistName").asText()).isEqualTo("Banda");
        assertThat(result.get("sizeTier").asText()).isEqualTo("NO_SPOTIFY");
        assertThat(result.get("price").asInt()).isEqualTo(20);
        assertThat(result.get("distanceMeters").asInt()).isBetween(50, 150);
        assertThat(result.at("/linkedTrack/playable").asBoolean()).isFalse();

        assertThat(expect(radar(20, 20).param("genres", "INDIE", "ROCK").param("maxPriceEur", "20"), 200).get("results")).hasSize(1);
        assertThat(expect(radar(20, 20).param("genres", "JAZZ"), 200).get("results")).isEmpty();
        assertThat(expect(radar(20, 20).param("maxPriceEur", "19.99"), 200).get("results")).isEmpty();
        assertThat(expect(radar(20, 20).param("dateRange", "TODAY"), 200).get("results")).hasSize(1);
    }

    @Test
    @DisplayName("Lejos del ecuador también salen los conciertos que quedan al este, dentro del radio")
    void alEste() throws Exception {
        event(artist("Banda"), TOMORROW, 60.0, 10.052);
        JsonNode radar = expect(radar(60, 10), 200);
        assertThat(radar.get("filtersWereWidened").asBoolean()).isFalse();
        assertThat(radar.at("/results/0/distanceMeters").asInt()).isBetween(2800, 3000);
    }

    @Test
    @DisplayName("Sin nada cerca amplía el radio y lo dice")
    void amplia() throws Exception {
        event(artist("Banda"), TOMORROW, 30.05, 30.0);
        JsonNode radar = expect(radar(30, 30), 200);
        assertThat(radar.get("filtersWereWidened").asBoolean()).isTrue();
        assertThat(radar.get("results")).hasSize(1);
    }

    @Test
    @DisplayName("Un artista con Spotify lleva su primera canción con fragmento")
    void cancion() throws Exception {
        UUID artist = artist("Con Spotify");
        String spotifyId = artist.toString().replace("-", "").substring(0, 22);
        jdbc.update("UPDATE artists SET spotify_artist_id = ? WHERE id = ?", spotifyId, artist);
        event(artist, TOMORROW, 35.0, 35.0);
        HTTP.stubFor(com.github.tomakehurst.wiremock.client.WireMock.post(urlPathEqualTo("/spotify/token"))
                .willReturn(okJson("{\"access_token\": \"t\", \"expires_in\": 3600}")));
        HTTP.stubFor(com.github.tomakehurst.wiremock.client.WireMock.get(urlPathEqualTo("/spotify/artists/" + spotifyId + "/top-tracks"))
                .willReturn(okJson("""
                        {"tracks": [{"id": "1", "name": "Muda"}, {"id": "2", "name": "Suena", "preview_url": "https://p.scdn.co/2"}]}""")));

        JsonNode track = expect(radar(35, 35), 200).at("/results/0/linkedTrack");
        assertThat(track.get("trackTitle").asText()).isEqualTo("Suena");
        assertThat(track.get("previewUrl").asText()).isEqualTo("https://p.scdn.co/2");
        assertThat(track.get("playable").asBoolean()).isTrue();
    }

    private static MockHttpServletRequestBuilder radar(double lat, double lng) {
        return get("/api/v1/discovery/proximity/nearby").with(fan(UUID.randomUUID()))
                .param("lat", String.valueOf(lat)).param("lng", String.valueOf(lng)).param("radiusMeters", "3000");
    }
}
