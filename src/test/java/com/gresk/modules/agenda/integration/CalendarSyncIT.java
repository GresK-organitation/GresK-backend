package com.gresk.modules.agenda.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.gresk.modules.agenda.application.port.in.RenewCalendarWatchesUseCase;
import com.gresk.modules.agenda.application.port.in.SyncAllCalendarsUseCase;
import com.gresk.support.CommunityIntegrationTest;
import com.gresk.support.Concurrently;
import com.gresk.support.ExternalServices;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** Conectar calendarios, sincronizarlos en los dos sentidos y desconectarlos, con PostgreSQL y Google simulado. */
class CalendarSyncIT extends CommunityIntegrationTest {

    private static final String SYNC = "/api/v1/agenda/calendar-sync";
    private static final String EVENTS = "/google/calendar/v3/calendars/primary/events";

    @Autowired private SyncAllCalendarsUseCase syncAll;
    @Autowired private RenewCalendarWatchesUseCase renewWatches;

    @BeforeEach
    void google() {
        jdbc.update("DELETE FROM calendar_sync_accounts WHERE promoter_id = ?", PROMOTER);
        jdbc.update("DELETE FROM agenda_entries WHERE promoter_id = ?", PROMOTER);
        ExternalServices.HTTP.stubFor(WireMock.post("/google-oauth/token")
                .willReturn(WireMock.okJson("{\"access_token\":\"acceso\",\"refresh_token\":\"refresco\",\"expires_in\":3600}")));
        ExternalServices.HTTP.stubFor(WireMock.post("/google-oauth/revoke").willReturn(WireMock.ok()));
        ExternalServices.HTTP.stubFor(WireMock.get("/google/oauth2/v2/userinfo").willReturn(WireMock.okJson("{\"email\":\"agenda@example.com\"}")));
        ExternalServices.HTTP.stubFor(WireMock.post(EVENTS).willReturn(WireMock.okJson("{\"etag\":\"v1\"}")));
        pull("[]", "s0");
    }

    private static void pull(String items, String next) {
        ExternalServices.HTTP.stubFor(WireMock.get(WireMock.urlPathEqualTo(EVENTS))
                .willReturn(WireMock.okJson("{\"items\":" + items + ",\"nextSyncToken\":\"" + next + "\"}")));
    }

    @Test
    @DisplayName("Conectar, traer y llevar eventos dos veces, y desconectar")
    void recorridoCompleto() throws Exception {
        String url = connect();
        String stored = jdbc.queryForObject("SELECT access_token_ciphertext FROM calendar_sync_accounts WHERE promoter_id = ?", String.class, PROMOTER);
        assertThat(stored).doesNotContain("acceso");

        Instant soon = Instant.now().plus(5, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS);
        expect(post("/api/v1/agenda/entries").contentType(MediaType.APPLICATION_JSON).with(promoter(PROMOTER))
                .content("{\"type\":\"APPOINTMENT\",\"title\":\"Local\",\"startAt\":\"" + soon + "\"}"), 201);
        pull("[{\"id\":\"ext\",\"summary\":\"Traído\",\"etag\":\"e1\",\"start\":{\"dateTime\":\"" + soon + "\"}}]", "s1");
        JsonNode first = expect(post(url + "/sync-now").with(promoter(PROMOTER)), 200);
        assertThat(first.get("pulledCount").asInt()).isEqualTo(1);
        assertThat(first.get("pushedCount").asInt()).isEqualTo(1);

        pull("[{\"id\":\"ext\",\"summary\":\"Cambiado\",\"etag\":\"e2\",\"start\":{\"dateTime\":\"" + soon + "\"}}]", "s2");
        assertThat(expect(post(url + "/sync-now").with(promoter(PROMOTER)), 200).get("pushedCount").asInt()).as("lo ya enviado no se repite").isZero();
        assertThat(titles()).containsExactlyInAnyOrder("Local", "Cambiado");

        pull("[{\"id\":\"ext\",\"status\":\"cancelled\"}]", "s3");
        syncAll.execute();
        assertThat(titles()).containsExactly("Local");
        assertThat(jdbc.queryForObject("SELECT sync_token FROM calendar_sync_accounts WHERE promoter_id = ?", String.class, PROMOTER)).isEqualTo("s3");

        expect(delete(url).with(promoter(PROMOTER)), 204);
        ExternalServices.HTTP.verify(WireMock.postRequestedFor(WireMock.urlEqualTo("/google-oauth/revoke")));
        assertThat(expect(post(url + "/sync-now").with(promoter(PROMOTER)), 422).get("code").asText()).isEqualTo("CALENDAR_SYNC_NOT_CONNECTED");
        assertThat(connect()).as("volver a conectar es la misma cuenta").isEqualTo(url);
    }

    @Test
    @DisplayName("Si Google falla se queda en error, se sigue intentando y se recupera sola")
    void recuperacion() throws Exception {
        String url = connect();
        ExternalServices.HTTP.stubFor(WireMock.get(WireMock.urlPathEqualTo(EVENTS)).willReturn(WireMock.badRequest().withBody("secreto")));
        assertThat(expect(post(url + "/sync-now").with(promoter(PROMOTER)), 502).get("code").asText()).isEqualTo("CALENDAR_PROVIDER_FAILED");
        assertThat(account().get("status").asText()).isEqualTo("ERROR");
        assertThat(account().get("lastError").asText()).doesNotContain("secreto").isNotBlank();
        pull("[]", "s1");
        syncAll.execute();
        assertThat(account().get("status").asText()).isEqualTo("CONNECTED");
        assertThat(account().get("lastError").isNull()).isTrue();
    }

    @Test
    @DisplayName("Dos sincronizaciones a la vez no duplican nada")
    void simultaneas() throws Exception {
        String url = connect();
        Instant soon = Instant.now().plus(5, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS);
        ExternalServices.HTTP.stubFor(WireMock.get(WireMock.urlPathEqualTo(EVENTS)).willReturn(WireMock.okJson(
                "{\"items\":[{\"id\":\"ext\",\"summary\":\"Uno\",\"etag\":\"e1\",\"start\":{\"dateTime\":\"" + soon + "\"}}],\"nextSyncToken\":\"s1\"}")
                .withFixedDelay(800)));
        List<Integer> statuses = Concurrently.run(List.of(statusOf(post(url + "/sync-now").with(promoter(PROMOTER))),
                statusOf(post(url + "/sync-now").with(promoter(PROMOTER)))));
        assertThat(statuses).containsExactlyInAnyOrder(200, 409);
        assertThat(titles()).containsExactly("Uno");
    }

    @Test
    @DisplayName("El aviso de Google solo vale por el canal abierto y con su secreto")
    void canal() throws Exception {
        connect();
        ExternalServices.HTTP.stubFor(WireMock.post(EVENTS + "/watch").willReturn(WireMock.okJson(
                "{\"id\":\"canal\",\"resourceId\":\"r\",\"expiration\":" + Instant.now().plus(7, ChronoUnit.DAYS).toEpochMilli() + "}")));
        renewWatches.execute();
        renewWatches.execute();
        ExternalServices.HTTP.verify(1, WireMock.postRequestedFor(WireMock.urlEqualTo(EVENTS + "/watch")));
        String secret = jdbc.queryForObject("SELECT client_state_secret FROM calendar_sync_accounts WHERE promoter_id = ?", String.class, PROMOTER);
        expect(post(SYNC + "/webhook/google").header("X-Goog-Channel-ID", "canal").header("X-Goog-Channel-Token", secret), 200);
        expect(post(SYNC + "/webhook/google").header("X-Goog-Channel-ID", "canal").header("X-Goog-Channel-Token", "otro"), 401);
    }

    private String connect() throws Exception {
        String authorize = expect(get(SYNC + "/google/authorize").with(promoter(PROMOTER)), 200).get("authorizationUrl").asText();
        String state = UriComponentsBuilder.fromUriString(authorize).build().getQueryParams().getFirst("state");
        expect(get(SYNC + "/google/callback").param("code", "codigo").param("state", state), 302);
        JsonNode account = account();
        assertThat(account.get("status").asText()).isEqualTo("CONNECTED");
        assertThat(account.get("externalAccountEmail").asText()).isEqualTo("agenda@example.com");
        return SYNC + "/" + account.get("id").asText();
    }

    private JsonNode account() throws Exception {
        return expect(get(SYNC).with(promoter(PROMOTER)), 200).get(0);
    }

    private List<String> titles() {
        return jdbc.queryForList("SELECT title FROM agenda_entries WHERE promoter_id = ?", String.class, PROMOTER);
    }
}
