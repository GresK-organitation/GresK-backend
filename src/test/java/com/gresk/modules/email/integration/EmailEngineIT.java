package com.gresk.modules.email.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.gresk.modules.email.EmailFixtures;
import com.gresk.modules.email.application.port.in.IngestEmailUseCase;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.port.out.EmailSenderPort;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.port.out.FileStoragePort;
import com.gresk.support.AbstractIntegrationTest;
import com.gresk.support.Concurrently;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.lessThanOrExactly;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.gresk.support.Callers.promoter;
import static com.gresk.support.ExternalServices.HTTP;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** De un mensaje de Gmail a la bandeja, con PostgreSQL de verdad y Gmail y Claude simulados. */
class EmailEngineIT extends AbstractIntegrationTest {

    private static final String ME = "/api/v1/promoters/me";
    private static final String GMAIL = "/gmail/gmail/v1/users/me";

    @Autowired private MockMvc mvc;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private ObjectMapper json;
    @Autowired private IngestEmailUseCase ingest;
    @Autowired private EmailSenderPort sender;
    @MockitoBean private FileStoragePort storage;

    private UUID owner;
    private String address;

    @BeforeEach
    void seed() {
        owner = UUID.randomUUID();
        address = owner + "@example.com";
        UUID account = UUID.randomUUID();
        jdbc.update("INSERT INTO accounts (id, email, password_hash, status) VALUES (?, ?, 'x', 'ACTIVE')", account, account + "@example.com");
        jdbc.update("INSERT INTO promoters (id, account_id, email, name, street, city, country) VALUES (?, ?, ?, 'Promotora', 'Gran Vía 1', 'Barcelona', 'España')",
                owner, account, address);
    }

    @Test
    void conectarGmailYRecibirUnAvisoDosVecesTraeElCorreoUnaVez() throws Exception {
        connect();
        assertThat(jdbc.queryForObject("SELECT refresh_token FROM promoter_gmail_tokens WHERE promoter_id = ?", String.class, owner)).doesNotContain("r1");
        HTTP.stubFor(WireMock.get(urlPathEqualTo(GMAIL + "/history")).withQueryParam("startHistoryId", equalTo("100"))
                .willReturn(okJson("{\"historyId\": \"120\", \"history\": [{\"messagesAdded\": [{\"message\": {\"id\": \"m1\", \"labelIds\": [\"Label_7\"]}}, "
                        + "{\"message\": {\"id\": \"personal\", \"labelIds\": [\"INBOX\"]}}]}]}")));
        HTTP.stubFor(WireMock.get(urlPathEqualTo(GMAIL + "/messages/m1")).willReturn(okJson(message("m1", "Horario de llegada"))));
        HTTP.stubFor(WireMock.get(urlPathEqualTo(GMAIL + "/messages/m1/attachments/a1")).willReturn(okJson("{\"data\": \"JVBERi0xLjcK\"}")));

        Concurrently.run(Collections.nCopies(4, () -> push(120)));
        JsonNode email = awaitProcessed("m1");
        push(120);

        assertThat(email.get("classification").asText()).isEqualTo("HORARIO");
        assertThat(count("email_messages")).isEqualTo(1);
        assertThat(count("email_attachments")).isEqualTo(1);
        await().untilAsserted(() -> assertThat(read(get("/api/v1/email/gmail/status")).get("lastSyncedAt").isNull()).isFalse());
        assertThat(read(get("/api/v1/email/gmail/status")).get("connected").asBoolean()).isTrue();
        assertThat(jdbc.queryForObject("SELECT last_history_id FROM promoter_gmail_tokens WHERE promoter_id = ?", Long.class, owner)).isEqualTo(120);
    }

    @Test
    void elMismoMensajeALaVezSeGuardaUnaSolaYPuedeLlegarADosPromotoras() throws Exception {
        String id = "m-" + UUID.randomUUID();
        List<EmailMessage> stored = Concurrently.run(Collections.nCopies(4, () -> ingest.execute(PromoterId.of(owner), EmailFixtures.incoming(id, "Horario"))));
        assertThat(stored).extracting(EmailMessage::getId).containsOnly(stored.getFirst().getId());

        UUID first = owner;
        seed();
        ingest.execute(PromoterId.of(owner), EmailFixtures.incoming(id, "Horario"));
        assertThat(count("email_messages")).isEqualTo(1);
        assertThat(owner).isNotEqualTo(first);
    }

    @Test
    void loQueSacaClaudeDeUnCorreoEsperaALaPromotora() throws Exception {
        UUID event = UUID.randomUUID();
        jdbc.update("INSERT INTO events (id, title, promoter_id) VALUES (?, 'Festival', ?)", event, owner);
        claude("""
                {"classification": "RIDER", "confidence": 0.95, "entities": [{"type": "RIDER_ITEM", "key": "monitores", "value": "6", "confidence": 0.9}],
                 "rider_data": {"monitores": 6}, "suggested_reply_subject": "Re: Rider", "suggested_reply_body": "Confirmado"}""");
        ingest.execute(PromoterId.of(owner), EmailFixtures.incoming("previo", "Horario"));
        JsonNode previous = awaitProcessed("previo");
        send(patch(ME + "/emails/" + previous.get("id").asText() + "/link"), "{\"eventId\": \"" + event + "\"}").andExpect(status().isOk());

        ingest.execute(PromoterId.of(owner), EmailFixtures.incoming("rider", "Rider nuevo"));
        awaitProcessed("rider");

        String rider = ME + "/events/" + event + "/rider";
        send(get(rider), null).andExpect(status().isNoContent());
        JsonNode version = read(get(rider + "/versions")).at("/content/0");
        assertThat(version.get("confirmedAt").isNull()).isTrue();
        send(post(rider + "/versions/" + version.get("id").asText() + "/confirm"), null).andExpect(status().isOk());
        assertThat(read(get(rider)).at("/riderData/monitores").asInt()).isEqualTo(6);

        assertThat(read(get(ME + "/drafts")).get("total").asInt()).isEqualTo(1);
        verifyNoInteractions(sender);
        assertThat(jdbc.queryForObject("SELECT tokens FROM ai_usage WHERE promoter_id = ?", Long.class, owner)).isPositive();
        assertThat(HTTP.findAll(postRequestedFor(urlPathEqualTo("/anthropic/v1/messages")))).isNotEmpty()
                .allSatisfy(request -> assertThat(request.getBodyAsString()).contains("correo_no_fiable").doesNotContain("sala@example.com"));
    }

    @Test
    void siClaudeFallaElCorreoSeVeYDiceElMotivo() throws Exception {
        HTTP.stubFor(WireMock.post(urlPathEqualTo("/anthropic/v1/messages")).willReturn(aResponse().withStatus(500).withBody("detalle interno")));
        ingest.execute(PromoterId.of(owner), EmailFixtures.incoming("rider", "Rider nuevo"));

        await().until(() -> "FAILED".equals(find("rider").path("processingStatus").asText()));
        JsonNode email = find("rider");
        assertThat(email.get("classification").asText()).isEqualTo("RIDER");
        assertThat(read(get(ME + "/emails/" + email.get("id").asText())).get("lastError").asText()).isEqualTo("AI_UNAVAILABLE");
        HTTP.verify(lessThanOrExactly(2), postRequestedFor(urlPathEqualTo("/anthropic/v1/messages")));
    }

    @Test
    void aprobarUnBorradorDosVecesALaVezLoEnviaUna() throws Exception {
        connect();
        when(sender.send(any(), any(), any())).thenReturn(new EmailSenderPort.SentEmail("enviado", "thread-1", "<e@x>"));
        ingest.execute(PromoterId.of(owner), EmailFixtures.incoming("m1", "Horario"));
        UUID email = UUID.fromString(awaitProcessed("m1").get("id").asText());
        UUID draft = UUID.randomUUID();
        jdbc.update("INSERT INTO email_draft_replies (id, email_id, promoter_id, draft_type, subject, body, status, created_at) VALUES (?, ?, ?, 'HORARIO', 'Re', 'Vale', 'PENDING_REVIEW', now())",
                draft, email, owner);

        List<Integer> statuses = Concurrently.run(Collections.nCopies(4, () -> send(post(ME + "/drafts/" + draft + "/approve"), null).andReturn().getResponse().getStatus()));

        assertThat(statuses).containsOnlyOnce(200).contains(409);
        verify(sender, times(1)).send(any(), any(), any());
        assertThat(read(get(ME + "/emails/" + email + "/thread")).get("total").asInt()).isEqualTo(2);
        send(delete("/api/v1/email/gmail/disconnect"), null).andExpect(status().isNoContent());
        assertThat(count("promoter_gmail_tokens")).isZero();
    }

    @Test
    void losDocumentosYLasNegociacionesSeVenEnSuProduccion() throws Exception {
        UUID show = UUID.randomUUID();
        jdbc.update("INSERT INTO shows (id, promoter_id, name) VALUES (?, ?, 'Rock en la Rambla')", show, owner);
        when(storage.signedDownloadUrl(any(), any(), any())).thenReturn(new FileStoragePort.SignedUrl("https://s3.example/x", Instant.now()));
        ingest.execute(PromoterId.of(owner), EmailFixtures.incoming("m1", "Horario"));
        String email = awaitProcessed("m1").get("id").asText();
        UUID file = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO email_attachments (id, email_id, promoter_id, part_id, filename, mime_type, size_bytes, sha256, storage_key, kind, review_status, created_at)
                VALUES (?, ?, ?, '1', 'rider.pdf', 'application/pdf', 4, 'x', 'clave', 'RIDER', 'PENDING_REVIEW', now())""", file, UUID.fromString(email), owner);
        send(patch(ME + "/attachments/" + file + "/review"), "{\"decision\": \"ACCEPT\"}").andExpect(status().isConflict());
        send(get(ME + "/emails/" + email + "/negotiation"), null).andExpect(status().isNoContent());
        claude("{\"summary\": \"Sube el alquiler\", \"negotiation_status\": \"OPEN\", \"terms\": [{\"key\": \"alquiler\", \"value\": \"2.400 EUR\", \"message_index\": 1}]}");

        send(patch(ME + "/emails/" + email + "/link"), "{\"showId\": \"" + show + "\"}").andExpect(status().isOk());
        send(patch(ME + "/attachments/" + file + "/review"), "{\"decision\": \"ACCEPT\"}").andExpect(status().isOk());
        send(post(ME + "/emails/" + email + "/negotiation/refresh"), null).andExpect(status().isOk()).andExpect(jsonPath("$.terms[0].sourceEmailId").value(email));

        JsonNode document = read(get(ME + "/shows/" + show + "/documents")).at("/content/0");
        assertThat(document.get("sender").asText()).isEqualTo("Sala Apolo");
        assertThat(document.get("reviewStatus").asText()).isEqualTo("ACCEPTED");
        assertThat(read(get(ME + "/shows/" + show + "/negotiations")).at("/content/0/summary").asText()).isEqualTo("Sube el alquiler");
        assertThat(read(get(ME + "/emails/" + email + "/negotiation")).get("status").asText()).isEqualTo("OPEN");
        assertThat(read(get(ME + "/attachments/" + file + "/download-url")).get("url").asText()).isEqualTo("https://s3.example/x");
        for (String foreign : List.of("/emails/" + email, "/emails/" + email + "/negotiation", "/attachments/" + file + "/download-url", "/shows/" + show + "/documents")) {
            mvc.perform(get(ME + foreign).with(promoter(UUID.randomUUID()))).andExpect(status().isNotFound());
        }
    }

    /** Todo el recorrido: pedir la página de Google, volver con el código y dejar la cuenta lista. */
    private void connect() throws Exception {
        HTTP.stubFor(WireMock.post(urlPathEqualTo("/gmail-oauth/token")).willReturn(okJson("{\"access_token\": \"a1\", \"refresh_token\": \"r1\", \"expires_in\": 3600}")));
        HTTP.stubFor(WireMock.get(urlPathEqualTo(GMAIL + "/profile")).willReturn(okJson("{\"emailAddress\": \"" + address + "\", \"historyId\": \"100\"}")));
        HTTP.stubFor(WireMock.post(urlPathEqualTo(GMAIL + "/watch")).willReturn(okJson("{\"expiration\": \"" + Instant.now().plusSeconds(600_000).toEpochMilli() + "\"}")));
        HTTP.stubFor(WireMock.post(urlPathEqualTo(GMAIL + "/stop")).willReturn(aResponse().withStatus(204)));
        HTTP.stubFor(WireMock.get(urlPathEqualTo(GMAIL + "/history")).willReturn(okJson("{\"historyId\": \"100\"}")));
        String url = read(get("/api/v1/email/gmail/connect")).get("authorizationUrl").asText();
        String state = url.replaceAll(".*[?&]state=([^&]+).*", "$1");
        mvc.perform(get("/api/v1/email/gmail/callback").param("code", "c").param("state", state)).andExpect(status().isFound())
                .andExpect(header().string("Location", endsWith("connected=true")));
        await().until(() -> !read(get("/api/v1/email/gmail/status")).get("lastSyncedAt").isNull());
        assertThat(read(get("/api/v1/email/gmail/status")).get("label").isNull()).as("hasta elegirla no se lee nada").isTrue();
        HTTP.stubFor(WireMock.get(urlPathEqualTo(GMAIL + "/labels")).willReturn(okJson("{\"labels\": [{\"id\": \"Label_7\", \"name\": \"Conciertos\", \"type\": \"user\"}]}")));
        send(put("/api/v1/email/gmail/label"), "{\"labelId\": \"Label_9\"}").andExpect(status().isBadRequest());
        send(put("/api/v1/email/gmail/label"), "{\"labelId\": \"Label_7\"}").andExpect(status().isOk());
        assertThat(read(get("/api/v1/email/gmail/status")).get("label").get("name").asText()).isEqualTo("Conciertos");
    }

    private int push(long historyId) throws Exception {
        String data = Base64.getEncoder().encodeToString(("{\"emailAddress\": \"" + address + "\", \"historyId\": " + historyId + "}").getBytes());
        return mvc.perform(post("/api/v1/email/gmail/webhook").param("token", "test-webhook-token").contentType(APPLICATION_JSON)
                .content("{\"message\": {\"data\": \"" + data + "\"}}")).andExpect(status().isNoContent()).andReturn().getResponse().getStatus();
    }

    private void claude(String answer) throws Exception {
        HTTP.stubFor(WireMock.post(urlPathEqualTo("/anthropic/v1/messages")).willReturn(okJson("""
                {"id": "msg_1", "type": "message", "role": "assistant", "model": "m", "stop_reason": "end_turn",
                 "content": [{"type": "text", "text": %s}], "usage": {"input_tokens": 100, "output_tokens": 20}}""".formatted(json.writeValueAsString(answer)))));
    }

    private String message(String id, String subject) {
        return """
                {"id": "%s", "threadId": "t1", "labelIds": ["INBOX"], "internalDate": "1764583200000", "payload": {"mimeType": "multipart/mixed",
                 "headers": [{"name": "From", "value": "Sala <sala@example.com>"}, {"name": "Subject", "value": "%s"}],
                 "parts": [{"mimeType": "text/plain", "body": {"data": "SG9sYQ"}},
                           {"partId": "1", "mimeType": "application/pdf", "filename": "plano.pdf", "body": {"attachmentId": "a1"}}]}}""".formatted(id, subject);
    }

    private JsonNode awaitProcessed(String externalId) throws Exception {
        await().until(() -> "DONE".equals(find(externalId).path("processingStatus").asText()));
        return find(externalId);
    }

    private JsonNode find(String externalId) throws Exception {
        List<UUID> ids = jdbc.queryForList("SELECT id FROM email_messages WHERE promoter_id = ? AND message_id_external = ?", UUID.class, owner, externalId);
        return ids.isEmpty() ? json.createObjectNode() : read(get(ME + "/emails/" + ids.getFirst()));
    }

    private int count(String table) {
        return jdbc.queryForObject("SELECT count(*) FROM " + table + " WHERE promoter_id = ?", Integer.class, owner);
    }

    private JsonNode read(MockHttpServletRequestBuilder request) throws Exception {
        return json.readTree(send(request, null).andExpect(status().isOk()).andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String body) throws Exception {
        return mvc.perform((body == null ? request : request.contentType(APPLICATION_JSON).content(body)).with(promoter(owner)));
    }
}
