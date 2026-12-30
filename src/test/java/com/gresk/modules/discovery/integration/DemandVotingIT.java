package com.gresk.modules.discovery.integration;

import com.gresk.support.CommunityIntegrationTest;
import com.gresk.support.Concurrently;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.stream.Stream;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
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

        JsonNode onlyBigCities = expect(get(url("heatmap")).param("minVotesPerCell", "2").with(fan(fan)), 200);
        assertThat(onlyBigCities.get("cells")).hasSize(1);
        assertThat(onlyBigCities.get("totalActive").asInt()).isEqualTo(3);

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
    @DisplayName("Diez votos al día: retirarlos no da más, y repetir uno que sigue activo no cuenta")
    void masDeDiezVotosEnUnDia_429() throws Exception {
        UUID fan = user("Madrid");
        for (int i = 0; i < 10; i++) {
            artist = artist("Banda " + i);
            expect(vote(fan), 200);
        }
        expect(vote(fan), 200);
        expect(delete(votes()).with(fan(fan)), 204);
        artist = artist("Banda 11");
        assertThat(expect(vote(fan), 429).get("code").asText()).isEqualTo("DEMAND_VOTE_RATE_LIMIT_EXCEEDED");
    }

    @Test
    void unArtistaQueNoExiste_404_yUnaPersonaSinCiudad_422() throws Exception {
        assertThat(expect(vote(user("·")), 422).get("code").asText()).isEqualTo("CITY_REQUIRED_TO_VOTE");
        artist = UUID.randomUUID();
        assertThat(expect(vote(user("Madrid")), 404).get("code").asText()).isEqualTo("ARTIST_NOT_FOUND");
    }

    @Test
    @DisplayName("Varios toques a la vez de la misma persona son un solo voto y ninguno falla")
    void votosSimultaneosDeUnaPersona() throws Exception {
        UUID fan = user("Madrid");
        assertThat(Concurrently.run(Stream.generate(() -> statusOf(vote(fan))).limit(5).toList())).containsOnly(200);
        assertThat(expect(get(url("summary")).with(fan(fan)), 200).get("totalActive").asInt()).isEqualTo(1);
    }

    @Test
    @DisplayName("Si varias personas alcanzan el umbral a la vez, se apunta una vez y ningún voto falla")
    void umbralSimultaneo() throws Exception {
        for (int i = 0; i < 24; i++) seedVote("madrid");
        List<Callable<Integer>> votes = new ArrayList<>();
        for (int i = 0; i < 5; i++) votes.add(statusOf(vote(user("Madrid"))));
        assertThat(Concurrently.run(votes)).containsOnly(200);
        assertThat(thresholds()).isEqualTo(1);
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

    @Test
    @DisplayName("El hito lo ven la promotora del artista y las de esa ciudad durante un mes; solo el mayor")
    void avisoDelUmbral() throws Exception {
        for (int i = 0; i < 24; i++) seedVote("girona");
        expect(vote(user("Girona")), 200);
        UUID local = newPromoter();
        UUID elsewhere = newPromoter();
        jdbc.update("UPDATE promoters SET city = 'Cuenca' WHERE id = ?", elsewhere);

        for (UUID promoter : List.of(PROMOTER, local)) {
            JsonNode milestone = milestone(promoter);
            assertThat(milestone.get("votes").asInt()).isEqualTo(25);
            assertThat(milestone.get("citySlug").asText()).isEqualTo("girona");
        }
        assertThat(milestone(elsewhere)).isNull();

        for (int i = 0; i < 24; i++) seedVote("girona");
        expect(vote(user("Girona")), 200);
        assertThat(milestone(local).get("votes").asInt()).isEqualTo(50);

        jdbc.update("UPDATE artist_city_demand_thresholds SET reached_at = now() - interval '31 days' WHERE artist_id = ?", artist);
        assertThat(milestone(local)).isNull();
    }

    /** El de este artista, o {@code null}. */
    private JsonNode milestone(UUID promoter) throws Exception {
        for (JsonNode one : expect(get("/api/v1/promoters/me/bring-them/milestones").with(promoter(promoter)), 200)) {
            if (one.get("artistId").asText().equals(artist.toString())) return one;
        }
        return null;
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
