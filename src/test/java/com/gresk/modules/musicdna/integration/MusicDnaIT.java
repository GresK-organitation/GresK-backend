package com.gresk.modules.musicdna.integration;

import com.gresk.modules.musicdna.application.port.in.CalculateUserMusicDnaUseCase;
import com.gresk.modules.musicdna.application.port.in.RecalculateActiveUsersMusicDnaUseCase;
import com.gresk.modules.musicdna.application.port.in.RefreshUserMusicDnaUseCase;
import com.gresk.shared.domain.id.UserId;
import com.gresk.support.CommunityIntegrationTest;
import com.gresk.support.Concurrently;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.RequestBuilder;

import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.stream.Stream;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** El ADN Musical por HTTP contra PostgreSQL: cálculo, histórico, carta compartida y perfil del público de un concierto. */
class MusicDnaIT extends CommunityIntegrationTest {

    private static final UUID OTHER_PROMOTER = UUID.fromString("11111111-1111-1111-1111-111111111102");

    @Autowired private CalculateUserMusicDnaUseCase calculate;
    @Autowired private RefreshUserMusicDnaUseCase refresh;
    @Autowired private RecalculateActiveUsersMusicDnaUseCase recalculateAll;

    @Test
    @DisplayName("Sin calcular, el propio es 204 y el de otra persona 404; calculado, lo ven los dos")
    void perfil() throws Exception {
        UUID fan = user("Girona");
        expect(get("/api/v1/users/me/music-dna").with(fan(fan)), 204);
        assertThat(expect(get("/api/v1/users/" + fan + "/music-dna").with(fan(user("Madrid"))), 404).get("code").asText())
                .isEqualTo("MUSIC_DNA_NOT_FOUND");

        attend(fan, 3);
        calculate.execute(UserId.of(fan));

        JsonNode mine = expect(get("/api/v1/users/me/music-dna").with(fan(fan)), 200);
        assertThat(mine.get("dataSufficiency").asText()).isEqualTo("EMERGING");
        assertThat(mine.at("/localismo/label").asText()).isEqualTo("Arraigado");
        assertThat(mine.at("/autenticidad/score").asDouble()).isEqualTo(10);
        assertThat(mine.get("summaryPhrase").asText()).contains(" · ");
        assertThat(expect(get("/api/v1/users/" + fan + "/music-dna").with(fan(user("Madrid"))), 200)).isEqualTo(mine);
    }

    @Test
    @DisplayName("Cada cálculo sustituye al anterior y queda en el histórico, el más reciente primero")
    void historico() throws Exception {
        UUID fan = user("Girona");
        calculate.execute(UserId.of(fan));
        attend(fan, 1);
        calculate.execute(UserId.of(fan));

        JsonNode history = expect(get("/api/v1/users/me/music-dna/history").with(fan(fan)), 200);
        assertThat(history).hasSize(2);
        assertThat(history.at("/1/summaryPhrase").asText()).isEqualTo("Sin datos suficientes");
        assertThat(expect(get("/api/v1/users/me/music-dna/history?limit=1").with(fan(fan)), 200)).hasSize(1);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM user_music_dna WHERE user_id = ?", Integer.class, fan)).isEqualTo(1);
    }

    @Test
    @DisplayName("Varios avisos a la vez de alguien sin ADN lo calculan una sola vez, sin errores")
    void avisosSimultaneos() throws Exception {
        UUID fan = user("Girona");
        Callable<Integer> notice = () -> {
            refresh.execute(UserId.of(fan));
            return 0;
        };
        assertThat(Concurrently.run(Collections.nCopies(5, notice))).containsOnly(0);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM user_music_dna_history WHERE user_id = ?", Integer.class, fan)).isEqualTo(1);
    }

    @Test
    void elJobSemanalRecalculaAQuienTieneActividadReciente() throws Exception {
        UUID fan = user("Girona");
        attend(fan, 1);
        recalculateAll.execute();
        expect(get("/api/v1/users/me/music-dna").with(fan(fan)), 200);
    }

    @Test
    @DisplayName("La carta se reutiliza mientras el ADN no cambia, se ve sin sesión y compartirla muchas veces cuenta una")
    void carta() throws Exception {
        UUID fan = user("Girona");
        assertThat(expect(post("/api/v1/users/me/music-dna/card").with(fan(fan)), 409).get("code").asText()).isEqualTo("MUSIC_DNA_NOT_SHAREABLE");
        attend(fan, 3);
        calculate.execute(UserId.of(fan));

        JsonNode card = expect(post("/api/v1/users/me/music-dna/card").with(fan(fan)), 200);
        String token = card.get("shareToken").asText();
        assertThat(card.get("shareUrl").asText()).endsWith("/adn-musical/" + token);
        assertThat(expect(post("/api/v1/users/me/music-dna/card").with(fan(fan)), 200).get("shareToken").asText()).isEqualTo(token);

        JsonNode shared = expect(get("/api/v1/music-dna/cards/" + token), 200);
        assertThat(shared.fieldNames()).toIterable().containsExactlyInAnyOrder("imageUrl", "summaryPhrase");
        assertThat(Concurrently.run(Stream.generate(() -> statusOf(share(token))).limit(5).toList())).containsOnly(202);
        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM music_dna_card_share_event e JOIN music_dna_card c ON c.id = e.card_id
                WHERE c.share_token = ?""", Integer.class, token)).isEqualTo(1);
        expect(get("/api/v1/music-dna/cards/no-existe"), 404);
        expect(share("no-existe"), 404);
    }

    @Test
    @DisplayName("El perfil del público solo sale a partir de 5 asistentes y solo para la promotora del concierto")
    void publico() throws Exception {
        UUID event = event(artist("Mourn"), Instant.now().minus(Duration.ofDays(3)), 41.4, 2.1);
        for (int i = 0; i < 4; i++) review(calculated(), event, true);
        JsonNode few = expect(insights(event, PROMOTER), 200);
        assertThat(few.get("sufficientData").asBoolean()).isFalse();
        assertThat(few.get("averageScores")).isEmpty();

        review(calculated(), event, true);
        JsonNode enough = expect(insights(event, PROMOTER), 200);
        assertThat(enough.get("sufficientData").asBoolean()).isTrue();
        assertThat(enough.get("sampleSize").asInt()).isEqualTo(5);
        assertThat(enough.at("/averageScores/LOCALISMO").asDouble()).isEqualTo(10);

        assertThat(expect(insights(event, OTHER_PROMOTER), 404).get("code").asText()).isEqualTo("EVENT_NOT_FOUND");
        expect(get("/api/v1/events/" + event + "/music-dna-insights").with(fan(user("Madrid"))), 403);
    }

    private UUID calculated() {
        UUID fan = user("Girona");
        attend(fan, 1);
        calculate.execute(UserId.of(fan));
        return fan;
    }

    private void attend(UUID fan, int concerts) {
        for (int i = 0; i < concerts; i++) {
            review(fan, event(artist("Mourn"), Instant.now().minus(Duration.ofDays(3)), 41.4, 2.1), true);
        }
    }

    private static RequestBuilder share(String token) {
        return post("/api/v1/music-dna/cards/" + token + "/shares").contentType("application/json").content("{\"channel\": \"generic\"}");
    }

    private static RequestBuilder insights(UUID event, UUID promoter) {
        return get("/api/v1/events/" + event + "/music-dna-insights").with(promoter(promoter));
    }
}
