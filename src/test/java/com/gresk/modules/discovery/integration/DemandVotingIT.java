package com.gresk.modules.discovery.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.support.CommunityIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** Los votos de «Bring Them» por HTTP contra PostgreSQL. */
class DemandVotingIT extends CommunityIntegrationTest {

    private UUID artist;

    @BeforeEach
    void artista() {
        artist = artist("Mourn");
    }

    @Test
    @DisplayName("Votar, repetir el voto, retirarlo y volver a votar: la persona cuenta una sola vez")
    void votarYRetirar() throws Exception {
        UUID fan = user("Málaga");

        JsonNode voted = expect(vote(fan), 200);
        assertThat(voted.get("active").asBoolean()).isTrue();
        assertThat(voted.get("totalActive").asInt()).isEqualTo(1);
        assertThat(voted.get("myCityActiveCount").asInt()).isEqualTo(1);
        assertThat(voted.get("cityDisplayName").asText()).isEqualTo("Málaga");
        assertThat(expect(vote(fan), 200).get("totalActive").asInt()).isEqualTo(1);

        expect(delete(votes()).with(fan(fan)), 204);
        expect(delete(votes()).with(fan(fan)), 204);
        assertThat(expect(get(url("summary")).with(fan(fan)), 200).get("totalActive").asInt()).isZero();
        assertThat(expect(vote(fan), 200).get("totalActive").asInt()).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT reactivation_count FROM artist_demand_signals WHERE artist_id = ?", Integer.class, artist)).isEqualTo(1);
    }

    @Test
    @DisplayName("El mapa de demanda agrupa por ciudad, con lo que falta para el siguiente umbral")
    void mapa() throws Exception {
        UUID fan = user("Madrid");
        expect(vote(fan), 200);
        expect(vote(user("madrid")), 200);
        expect(vote(user("Villarriba")), 200);

        JsonNode map = expect(get(url("heatmap")).with(fan(fan)), 200);
        assertThat(map.get("totalActive").asInt()).isEqualTo(3);
        assertThat(map.get("windowDays").asInt()).isEqualTo(28);
        assertThat(map.get("unresolvedCityCount").asInt()).isEqualTo(1);
        assertThat(map.at("/topUnresolvedSlugs/0").asText()).isEqualTo("villarriba");
        JsonNode madrid = map.at("/cells/0");
        assertThat(madrid.get("citySlug").asText()).isEqualTo("madrid");
        assertThat(madrid.get("countryCode").asText()).isEqualTo("ES");
        assertThat(madrid.get("latitude").asDouble()).isEqualTo(40.4168);
        assertThat(madrid.get("activeCount").asInt()).isEqualTo(2);
        assertThat(madrid.get("recentCount").asInt()).isEqualTo(2);
        assertThat(madrid.get("intensity").asDouble()).isEqualTo(1.0);
        assertThat(madrid.get("nextThreshold").asInt()).isEqualTo(25);
        assertThat(madrid.get("votesToNextThreshold").asInt()).isEqualTo(23);
        assertThat(map.at("/cells/1/latitude").isNull()).isTrue();

        JsonNode me = expect(get(url("me")).with(fan(fan)), 200);
        assertThat(me.get("demandedByMe").asBoolean()).isTrue();
        assertThat(me.get("myCitySlug").asText()).isEqualTo("madrid");
        assertThat(me.get("myCityActiveCount").asInt()).isEqualTo(2);
        assertThat(me.get("myCityRank").asInt()).isEqualTo(1);
    }

    @Test
    void unArtistaYaConsolidadoNoAdmiteVotos_409() throws Exception {
        profile(artist, "ESTABLISHED", 1);
        assertThat(expect(vote(user("Madrid")), 409).get("code").asText()).isEqualTo("ARTIST_NOT_ELIGIBLE_FOR_DEMAND");
    }

    @Test
    void masDeDiezVotosEnUnDia_429() throws Exception {
        UUID fan = user("Madrid");
        for (int i = 0; i < 10; i++) {
            artist = artist("Banda " + i);
            expect(vote(fan), 200);
        }
        artist = artist("Banda 11");
        assertThat(expect(vote(fan), 429).get("code").asText()).isEqualTo("DEMAND_VOTE_RATE_LIMIT_EXCEEDED");
    }

    @Test
    @DisplayName("Al llegar a 25 votos en una ciudad queda apuntado el umbral, una sola vez")
    void umbral() throws Exception {
        for (int i = 0; i < 24; i++) seedVote("madrid");
        UUID fan = user("Madrid");
        expect(vote(fan), 200);
        assertThat(thresholds()).isEqualTo(1);

        expect(delete(votes()).with(fan(fan)), 204);
        expect(vote(fan), 200);
        assertThat(thresholds()).isEqualTo(1);
    }

    void seedVote(String city) {
        jdbc.update("""
                INSERT INTO artist_demand_signals (id, artist_id, user_id, city, city_slug, first_raised_at)
                VALUES (?, ?, ?, ?, ?, now())""", UUID.randomUUID(), artist, user(city), city, city);
    }

    private int thresholds() {
        return jdbc.queryForObject("SELECT count(*) FROM artist_city_demand_thresholds WHERE artist_id = ? AND threshold = 25", Integer.class, artist);
    }

    private MockHttpServletRequestBuilder vote(UUID fan) {
        return post(votes()).with(fan(fan)).contentType("application/json").content("{\"source\": \"HEATMAP\"}");
    }

    private String votes() {
        return url("votes");
    }

    private String url(String resource) {
        return "/api/v1/discovery/bring-them/artists/" + artist + "/" + resource;
    }
}
