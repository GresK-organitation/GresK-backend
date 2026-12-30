package com.gresk.modules.agenda.infrastructure.adapter;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.stubbing.Scenario;
import com.gresk.modules.agenda.domain.exception.CalendarAuthorizationLostException;
import com.gresk.modules.agenda.domain.exception.CalendarProviderFailedException;
import com.gresk.modules.agenda.domain.model.AgendaEntry;
import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import com.gresk.modules.agenda.domain.model.valueobject.EntryDetails;
import com.gresk.modules.agenda.domain.model.valueobject.EntryType;
import com.gresk.modules.agenda.domain.model.valueobject.ExternalChanges;
import com.gresk.modules.agenda.domain.model.valueobject.ExternalEvent;
import com.gresk.modules.agenda.domain.model.valueobject.OAuthTokenRef;
import com.gresk.modules.agenda.domain.model.valueobject.WatchChannel;
import com.gresk.modules.agenda.domain.port.out.ExternalCalendarPort;
import com.gresk.modules.agenda.infrastructure.config.AgendaConfig;
import com.gresk.shared.domain.id.PromoterId;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.springboot3.circuitbreaker.autoconfigure.CircuitBreakerAutoConfiguration;
import io.github.resilience4j.springboot3.retry.autoconfigure.RetryAutoConfiguration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.aop.AopAutoConfiguration;
import org.springframework.boot.autoconfigure.http.HttpMessageConvertersAutoConfiguration;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.openfeign.FeignAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static com.github.tomakehurst.wiremock.client.WireMock.absent;
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.delete;
import static com.github.tomakehurst.wiremock.client.WireMock.deleteRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.ok;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.serverError;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Google Calendar y Microsoft Graph con la configuración real de {@code application.yml}, contra servidores simulados. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, classes = CalendarAdaptersTest.Clients.class, properties = {
        "CALENDAR_READ_TIMEOUT_MS=400", "GOOGLE_CALENDAR_CLIENT_ID=g-id", "GOOGLE_CALENDAR_CLIENT_SECRET=g-secret",
        "GOOGLE_CALENDAR_WEBHOOK_URL=https://api.example.com/google", "OUTLOOK_CLIENT_ID=o-id", "OUTLOOK_CLIENT_SECRET=o-secret",
        "OUTLOOK_WEBHOOK_URL=https://api.example.com/outlook", "resilience4j.retry.configs.external.wait-duration=10ms"})
class CalendarAdaptersTest {

    @Configuration
    @EnableFeignClients(basePackages = "com.gresk.modules.agenda.infrastructure.adapter")
    @ImportAutoConfiguration({FeignAutoConfiguration.class, HttpMessageConvertersAutoConfiguration.class, JacksonAutoConfiguration.class,
            AopAutoConfiguration.class, CircuitBreakerAutoConfiguration.class, RetryAutoConfiguration.class})
    @ComponentScan(basePackages = {"com.gresk.modules.agenda.infrastructure.adapter.google", "com.gresk.modules.agenda.infrastructure.adapter.outlook"})
    @Import(AgendaConfig.class)
    static class Clients {}

    private static final WireMockServer API = new WireMockServer(options().dynamicPort());
    private static final String EVENTS = "/google/calendar/v3/calendars/primary/events";
    private static final Instant START = Instant.parse("2030-01-07T09:00:00Z");

    @DynamicPropertySource
    static void urls(DynamicPropertyRegistry registry) {
        API.start();
        registry.add("gresk.agenda.google-calendar.api-url", () -> API.baseUrl() + "/google");
        registry.add("gresk.agenda.google-calendar.oauth-url", () -> API.baseUrl() + "/oauth");
        registry.add("gresk.agenda.outlook.graph-url", () -> API.baseUrl() + "/graph");
        registry.add("gresk.agenda.outlook.login-url", () -> API.baseUrl() + "/microsoft");
    }

    @Autowired private List<ExternalCalendarPort> calendars;
    @Autowired private CalendarTokenCipher cipher;
    @Autowired private CircuitBreakerRegistry breakers;

    @BeforeEach
    void reset() {
        API.resetAll();
        breakers.getAllCircuitBreakers().forEach(breaker -> breaker.reset());
    }

    @AfterAll
    static void stop() {
        API.stop();
    }

    private ExternalCalendarPort calendar(CalendarProvider provider) {
        return calendars.stream().filter(calendar -> calendar.provider() == provider).findFirst().orElseThrow();
    }

    private OAuthTokenRef tokens() {
        return new OAuthTokenRef(cipher.encrypt("acceso"), cipher.encrypt("refresco"), null);
    }

    private static AgendaEntry entry() {
        return AgendaEntry.create(PromoterId.of(UUID.randomUUID()), EntryType.APPOINTMENT, EntryDetails.of("Prueba", START, null, false), null);
    }

    @Test
    void autorizar_llevaLosDatosCodificados() {
        assertThat(calendar(CalendarProvider.GOOGLE).authorizationUrl("a+b")).startsWith("https://accounts.google.com/o/oauth2/auth?")
                .contains("client_id=g-id", "state=a%2Bb", "access_type=offline", "calendar.events%20email");
        assertThat(calendar(CalendarProvider.OUTLOOK).authorizationUrl("s")).contains("/common/oauth2/v2.0/authorize?", "client_id=o-id",
                "scope=offline_access%20Calendars.ReadWrite%20User.Read");
    }

    @Test
    void google_conectarRenovarYRetirar() {
        API.stubFor(post("/oauth/token").willReturn(okJson("{\"access_token\":\"acceso\",\"refresh_token\":\"refresco\",\"expires_in\":3600}")));
        API.stubFor(get("/google/oauth2/v2/userinfo").withHeader("Authorization", equalTo("Bearer acceso")).willReturn(okJson("{\"email\":\"yo@example.com\"}")));
        API.stubFor(post("/oauth/revoke").willReturn(ok()));
        ExternalCalendarPort google = calendar(CalendarProvider.GOOGLE);

        var connection = google.connect("co/digo");
        assertThat(connection.accountEmail()).isEqualTo("yo@example.com");
        assertThat(connection.tokens().accessTokenCiphertext()).doesNotContain("acceso");
        assertThat(cipher.decrypt(connection.tokens().refreshTokenCiphertext())).isEqualTo("refresco");
        API.verify(postRequestedFor(urlEqualTo("/oauth/token")).withRequestBody(containing("code=co%2Fdigo")).withRequestBody(containing("client_secret=g-secret")));

        API.stubFor(post("/oauth/token").willReturn(okJson("{\"access_token\":\"nuevo\",\"expires_in\":3600}")));
        OAuthTokenRef renewed = google.refresh(connection.tokens());
        assertThat(renewed.refreshTokenCiphertext()).as("sin otro, sigue el de antes").isEqualTo(connection.tokens().refreshTokenCiphertext());
        assertThat(renewed.needsRefresh(Instant.now())).isFalse();

        google.revoke(renewed);
        API.verify(postRequestedFor(urlEqualTo("/oauth/revoke")).withRequestBody(equalTo("token=refresco")));
    }

    @Test
    void google_traePorPaginas() {
        API.stubFor(get(urlPathEqualTo(EVENTS)).willReturn(okJson("""
                {"items":[{"id":"a","status":"confirmed","summary":"Reunión","etag":"v1","start":{"dateTime":"2030-01-07T10:00:00+01:00"},
                           "end":{"dateTime":"2030-01-07T11:00:00+01:00"}}],"nextPageToken":"p2"}""")));
        API.stubFor(get(urlPathEqualTo(EVENTS)).withQueryParam("pageToken", equalTo("p2")).willReturn(okJson("""
                {"items":[{"id":"b","status":"cancelled"},{"id":"c","summary":"Feria","start":{"date":"2030-07-01"},"end":{"date":"2030-07-02"}}],
                 "nextSyncToken":"s+/="}""")));
        ExternalCalendarPort google = calendar(CalendarProvider.GOOGLE);

        ExternalChanges changes = google.pull(tokens(), null);
        assertThat(changes.changed()).containsExactly(
                new ExternalEvent("a", "Reunión", START, START.plusSeconds(3600), false, "v1"),
                new ExternalEvent("c", "Feria", Instant.parse("2030-06-30T22:00:00Z"), Instant.parse("2030-06-30T22:00:00Z"), true, null));
        assertThat(changes.deletedIds()).containsExactly("b");
        assertThat(changes.nextSyncToken()).isEqualTo("s+/=");

        google.pull(tokens(), "s+/=");
        API.verify(getRequestedFor(urlPathEqualTo(EVENTS)).withQueryParam("syncToken", equalTo("s+/=")).withQueryParam("singleEvents", equalTo("true"))
                .withQueryParam("timeMin", absent()).withQueryParam("pageToken", absent()));
    }

    @Test
    void google_siOlvidaElPunto_empiezaDeNuevo() {
        API.stubFor(get(urlPathEqualTo(EVENTS)).willReturn(okJson("{\"items\":[],\"nextSyncToken\":\"nuevo\"}")));
        API.stubFor(get(urlPathEqualTo(EVENTS)).withQueryParam("syncToken", equalTo("viejo")).willReturn(aResponse().withStatus(410)));
        assertThat(calendar(CalendarProvider.GOOGLE).pull(tokens(), "viejo").nextSyncToken()).isEqualTo("nuevo");
    }

    @Test
    @DisplayName("Un corte se reintenta con el mismo id, y si el primero llegó no pasa nada")
    void google_crearEsRepetible() {
        AgendaEntry entry = entry();
        String id = entry.getId().toString().replace("-", "");
        API.stubFor(post(EVENTS).inScenario("corte").whenScenarioStateIs(Scenario.STARTED).willReturn(serverError()).willSetStateTo("llegó"));
        API.stubFor(post(EVENTS).inScenario("corte").whenScenarioStateIs("llegó").willReturn(aResponse().withStatus(409)));
        assertThat(calendar(CalendarProvider.GOOGLE).push(tokens(), entry)).isEqualTo(new ExternalCalendarPort.PushedEvent(id, null));
        API.verify(2, postRequestedFor(urlEqualTo(EVENTS)).withRequestBody(equalToJson("""
                {"id":"%s","summary":"Prueba","start":{"dateTime":"2030-01-07T09:00:00Z"},"end":{"dateTime":"2030-01-07T09:00:00Z"}}""".formatted(id))));
    }

    @Test
    void google_canal() {
        API.stubFor(post(EVENTS + "/watch").willReturn(okJson("{\"id\":\"c1\",\"resourceId\":\"r1\",\"expiration\":\"1893456000000\"}")));
        API.stubFor(post("/google/calendar/v3/channels/stop").willReturn(aResponse().withStatus(204)));
        ExternalCalendarPort google = calendar(CalendarProvider.GOOGLE);
        assertThat(google.canWatch()).isTrue();
        WatchChannel channel = google.watch(tokens(), "secreto");
        assertThat(channel).isEqualTo(new WatchChannel("c1", "r1", Instant.parse("2030-01-01T00:00:00Z")));
        API.verify(postRequestedFor(urlEqualTo(EVENTS + "/watch")).withRequestBody(matchingJsonPath("$.token", equalTo("secreto")))
                .withRequestBody(matchingJsonPath("$.address", equalTo("https://api.example.com/google"))));
        google.stopWatching(tokens(), channel);
        API.verify(postRequestedFor(urlEqualTo("/google/calendar/v3/channels/stop")).withRequestBody(equalToJson("{\"id\":\"c1\",\"resourceId\":\"r1\"}")));
    }

    @Test
    @DisplayName("Los errores no llevan lo que contestó el proveedor")
    void errores_segunLaRespuesta() {
        ExternalCalendarPort google = calendar(CalendarProvider.GOOGLE);
        OAuthTokenRef tokens = tokens();
        API.stubFor(get(urlPathEqualTo(EVENTS)).willReturn(aResponse().withStatus(500).withBody("secreto")));
        assertThatThrownBy(() -> google.pull(tokens, null)).isInstanceOf(CalendarProviderFailedException.class).hasMessageContaining("500")
                .hasMessageNotContaining("secreto").hasNoCause();
        API.verify(2, getRequestedFor(urlPathEqualTo(EVENTS)));
        API.stubFor(get(urlPathEqualTo(EVENTS)).willReturn(aResponse().withStatus(200).withFixedDelay(1500)));
        assertThatThrownBy(() -> google.pull(tokens, null)).isInstanceOf(CalendarProviderFailedException.class).hasMessageContaining("no contesta");
        breakers.circuitBreaker("googleCalendar").reset();
        API.stubFor(get(urlPathEqualTo(EVENTS)).willReturn(aResponse().withStatus(401)));
        assertThatThrownBy(() -> google.pull(tokens, null)).isInstanceOf(CalendarAuthorizationLostException.class);
        API.stubFor(post("/oauth/token").willReturn(aResponse().withStatus(400).withBody("{\"error\":\"invalid_grant\"}")));
        assertThatThrownBy(() -> google.refresh(tokens)).isInstanceOf(CalendarAuthorizationLostException.class);
        OAuthTokenRef otherKey = new OAuthTokenRef(new CalendarTokenCipher("").encrypt("x"), "x", null);
        assertThatThrownBy(() -> google.pull(otherKey, null)).as("cifrado con otra clave").isInstanceOf(CalendarAuthorizationLostException.class);
    }

    @Test
    void circuito_trasVariosFallos_dejaDeLlamar() {
        API.stubFor(get(urlPathEqualTo(EVENTS)).willReturn(serverError()));
        ExternalCalendarPort google = calendar(CalendarProvider.GOOGLE);
        OAuthTokenRef tokens = tokens();
        for (int i = 0; i < 4; i++) {
            assertThatThrownBy(() -> google.pull(tokens, null)).isInstanceOf(CalendarProviderFailedException.class);
        }
        int calls = API.findAll(getRequestedFor(urlPathEqualTo(EVENTS))).size();
        assertThatThrownBy(() -> google.pull(tokens, null)).hasMessageContaining("lleva un rato fallando");
        assertThat(API.findAll(getRequestedFor(urlPathEqualTo(EVENTS)))).hasSize(calls);
    }

    @Test
    void outlook_conectarYRenovar() {
        API.stubFor(post("/microsoft/common/oauth2/v2.0/token").willReturn(okJson("{\"access_token\":\"acceso\",\"refresh_token\":\"r2\",\"expires_in\":3600}")));
        API.stubFor(get("/graph/me").willReturn(okJson("{\"mail\":null,\"userPrincipalName\":\"yo@example.com\"}")));
        ExternalCalendarPort outlook = calendar(CalendarProvider.OUTLOOK);
        assertThat(outlook.connect("codigo").accountEmail()).isEqualTo("yo@example.com");
        assertThat(cipher.decrypt(outlook.refresh(tokens()).refreshTokenCiphertext())).isEqualTo("r2");
        outlook.revoke(tokens());
        API.stubFor(post("/microsoft/common/oauth2/v2.0/token").willReturn(okJson("{\"access_token\":\"acceso\"}")));
        assertThatThrownBy(() -> outlook.connect("codigo")).isInstanceOf(CalendarProviderFailedException.class);
        assertThat(outlook.refresh(tokens()).tokenExpiry()).isNull();
    }

    @Test
    void outlook_sigueLosEnlacesDeGraph() {
        String next = API.baseUrl() + "/graph/me/calendarView/delta?$skiptoken=a%2Bb%3D";
        String delta = API.baseUrl() + "/graph/me/calendarView/delta?$deltatoken=c%2Fd%3D";
        API.stubFor(get(urlPathEqualTo("/graph/me/calendarView/delta")).willReturn(okJson("""
                {"value":[{"id":"a","subject":"Reunión","@odata.etag":"v1","start":{"dateTime":"2030-01-07T09:00:00.0000000","timeZone":"UTC"},
                           "end":{"dateTime":"2030-01-07T10:00:00.0000000","timeZone":"UTC"}}],"@odata.nextLink":"%s"}""".formatted(next))));
        API.stubFor(get(urlPathEqualTo("/graph/me/calendarView/delta")).withQueryParam("$skiptoken", equalTo("a+b=")).willReturn(okJson("""
                {"value":[{"id":"b","@removed":{"reason":"deleted"}},{"id":"c","isAllDay":true,"start":{"dateTime":"2030-07-01T00:00:00.0000000"},
                           "end":{"dateTime":"2030-07-03T00:00:00.0000000"}}],"@odata.deltaLink":"%s"}""".formatted(delta))));
        ExternalCalendarPort outlook = calendar(CalendarProvider.OUTLOOK);

        ExternalChanges changes = outlook.pull(tokens(), null);
        assertThat(changes.changed()).containsExactly(
                new ExternalEvent("a", "Reunión", START, START.plusSeconds(3600), false, "v1"),
                new ExternalEvent("c", null, Instant.parse("2030-06-30T22:00:00Z"), Instant.parse("2030-07-01T22:00:00Z"), true, null));
        assertThat(changes.deletedIds()).containsExactly("b");
        assertThat(changes.nextSyncToken()).isEqualTo(delta);

        API.stubFor(get(urlPathEqualTo("/graph/me/calendarView/delta")).withQueryParam("$deltatoken", equalTo("c/d="))
                .withHeader("Authorization", equalTo("Bearer acceso")).willReturn(okJson("{\"value\":[],\"@odata.deltaLink\":\"" + delta + "2\"}")));
        assertThat(outlook.pull(tokens(), delta).nextSyncToken()).isEqualTo(delta + "2");
        assertThatThrownBy(() -> outlook.pull(tokens(), "https://malo.example/graph")).as("el token no sale de Graph")
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void outlook_crearYSuscribirse() {
        AgendaEntry entry = entry();
        API.stubFor(post("/graph/me/events").willReturn(okJson("{\"id\":\"o1\",\"@odata.etag\":\"v1\"}")));
        API.stubFor(post("/graph/subscriptions").willReturn(okJson("{\"id\":\"sub\",\"expirationDateTime\":\"2030-01-01T00:00:00Z\"}")));
        API.stubFor(delete("/graph/subscriptions/sub").willReturn(aResponse().withStatus(204)));
        ExternalCalendarPort outlook = calendar(CalendarProvider.OUTLOOK);
        assertThat(outlook.push(tokens(), entry)).isEqualTo(new ExternalCalendarPort.PushedEvent("o1", "v1"));
        API.verify(postRequestedFor(urlEqualTo("/graph/me/events")).withRequestBody(equalToJson("""
                {"subject":"Prueba","start":{"dateTime":"2030-01-07T09:00:00","timeZone":"UTC"},"end":{"dateTime":"2030-01-07T09:00:00","timeZone":"UTC"},
                 "transactionId":"%s"}""".formatted(entry.getId()))));
        WatchChannel channel = outlook.watch(tokens(), "secreto");
        assertThat(channel).isEqualTo(new WatchChannel("sub", null, Instant.parse("2030-01-01T00:00:00Z")));
        API.verify(postRequestedFor(urlEqualTo("/graph/subscriptions")).withRequestBody(matchingJsonPath("$.clientState", equalTo("secreto"))));
        outlook.stopWatching(tokens(), channel);
        API.verify(deleteRequestedFor(urlEqualTo("/graph/subscriptions/sub")));
    }
}
