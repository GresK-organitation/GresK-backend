package com.gresk.modules.tendencias.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.modules.tendencias.chronicle.application.port.out.FeedFetcherPort;
import com.gresk.modules.tendencias.chronicle.application.port.out.FetchedFeedEntry;
import com.gresk.modules.tendencias.chronicle.application.usecase.IngestChroniclesUseCase;
import com.gresk.support.CommunityIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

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

    @Autowired private FeedFetcherPort fetcher;
    @Autowired private IngestChroniclesUseCase ingest;

    @Test
    void soloSePublicaLoDeUnMedioAprobadoYSePuedeOcultar() throws Exception {
        String site = "https://" + UUID.randomUUID() + ".example";
        String body = "{\"name\": \"Medio\", \"feedUrl\": \"" + site + "/feed\", \"sourceUrl\": \"" + site + "\"}";
        when(fetcher.fetch(any())).thenReturn(List.of(
                new FetchedFeedEntry("g1", "Crónica " + site, "Un resumen", site + "/a", Instant.parse("2036-01-01T00:00:00Z"))));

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
}
