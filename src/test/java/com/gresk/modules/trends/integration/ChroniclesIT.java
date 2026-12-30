package com.gresk.modules.trends.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.modules.trends.application.port.in.IngestChroniclesUseCase;
import com.gresk.modules.trends.domain.model.FeedEntry;
import com.gresk.modules.trends.domain.port.out.FeedReaderPort;
import com.gresk.support.CommunityIntegrationTest;
import com.gresk.support.Concurrently;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static com.gresk.support.Callers.admin;
import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/** De que un admin registra un medio a que sus crónicas salen en Inicio. */
class ChroniclesIT extends CommunityIntegrationTest {

    private static final String ADMIN = "/api/v1/tendencias/admin";

    @Autowired private FeedReaderPort reader;
    @Autowired private IngestChroniclesUseCase ingest;

    @Test
    void soloSePublicaLoDeUnMedioAprobadoYSePuedeOcultar() throws Exception {
        String site = "https://" + UUID.randomUUID() + ".example";
        String body = "{\"name\": \"Medio\", \"feedUrl\": \"" + site + "/feed\", \"sourceUrl\": \"" + site + "\"}";
        when(reader.read(any())).thenReturn(List.of(
                new FeedEntry("g1", "Crónica " + site, "Un resumen", site + "/a", Instant.parse("2036-01-01T00:00:00Z"))));

        JsonNode source = expect(post(ADMIN + "/feed-sources").with(admin()).contentType(APPLICATION_JSON).content(body), 201);
        assertThat(source.get("status").asText()).isEqualTo("PENDING_APPROVAL");
        assertThat(expect(post(ADMIN + "/feed-sources").with(admin()).contentType(APPLICATION_JSON).content(body), 409).get("code").asText())
                .isEqualTo("DUPLICATE_FEED_SOURCE");
        expect(post(ADMIN + "/feed-sources").with(promoter(PROMOTER)).contentType(APPLICATION_JSON).content(body), 403);
        ingest.execute();
        assertThat(expect(get("/api/v1/tendencias/chronicles"), 200).toString()).doesNotContain(site);

        JsonNode approved = expect(put(ADMIN + "/feed-sources/" + source.get("id").asText() + "/approve").with(admin()), 200);
        assertThat(approved.get("status").asText()).isEqualTo("APPROVED");
        ingest.execute();
        ingest.execute();

        List<String> ids = jdbc.queryForList("SELECT id::text FROM chronicles WHERE link = ?", String.class, site + "/a");
        assertThat(ids).hasSize(1);
        assertThat(expect(get("/api/v1/tendencias/chronicles"), 200).toString()).contains("Crónica " + site, "Un resumen");
        mvc.perform(put(ADMIN + "/chronicles/" + ids.getFirst() + "/hide").with(admin()));
        assertThat(expect(get("/api/v1/tendencias/chronicles"), 200).toString()).doesNotContain(site);
        assertThat(expect(put(ADMIN + "/chronicles/" + ids.getFirst() + "/hide").with(admin()), 409).get("code").asText())
                .isEqualTo("INVALID_CHRONICLE_TRANSITION");

        expect(put(ADMIN + "/feed-sources/" + source.get("id").asText() + "/reject").with(admin()), 200);
        expect(put(ADMIN + "/feed-sources/" + source.get("id").asText() + "/reject").with(admin()), 409);
        expect(put(ADMIN + "/feed-sources/" + UUID.randomUUID() + "/approve").with(admin()), 404);
    }

    @Test
    void unArticuloQueYaTraeOtroMedioNoImpidePublicarLosDemas() throws Exception {
        String first = approvedSource();
        String second = approvedSource();
        String shared = "https://" + UUID.randomUUID() + ".example/compartido";
        when(reader.read(any())).thenReturn(List.of());
        when(reader.read(first)).thenReturn(List.of(entry("g1", shared)));
        when(reader.read(second)).thenReturn(List.of(entry("x1", shared), entry("x2", shared + "/otro")));

        ingest.execute();

        assertThat(jdbc.queryForList("SELECT link FROM chronicles WHERE link LIKE ? ORDER BY link", String.class, shared + "%"))
                .containsExactly(shared, shared + "/otro");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM feed_sources WHERE feed_url IN (?, ?) AND last_fetched_at IS NOT NULL", Integer.class, first, second))
                .isEqualTo(2);
        JsonNode page = expect(get("/api/v1/tendencias/chronicles").param("size", "1"), 200);
        assertThat(page.get("content")).hasSize(1);
        assertThat(page.get("total").asInt()).isGreaterThanOrEqualTo(2);
    }

    @Test
    void elMismoMedioRegistradoALaVezSeGuardaUnaVez() throws Exception {
        String feed = "https://" + UUID.randomUUID() + ".example/feed";
        List<Integer> answers = Concurrently.run(Stream.generate(() -> statusOf(post(ADMIN + "/feed-sources").with(admin())
                .contentType(APPLICATION_JSON).content("{\"name\": \"Medio\", \"feedUrl\": \"" + feed + "\"}"))).limit(4).toList());

        assertThat(answers).containsOnlyOnce(201).containsOnly(201, 409);
    }

    private static FeedEntry entry(String guid, String link) {
        return new FeedEntry(guid, "Crónica", "Un resumen", link, Instant.parse("2025-01-01T00:00:00Z"));
    }

    /** Devuelve la dirección de su feed. */
    private String approvedSource() {
        String feed = "https://" + UUID.randomUUID() + ".example/feed";
        jdbc.update("INSERT INTO feed_sources (id, name, feed_url, status) VALUES (?, 'Medio', ?, 'APPROVED')", UUID.randomUUID(), feed);
        return feed;
    }
}
