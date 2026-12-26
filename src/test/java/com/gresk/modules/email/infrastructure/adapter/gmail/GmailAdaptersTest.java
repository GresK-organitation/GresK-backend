package com.gresk.modules.email.infrastructure.adapter.gmail;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import com.gresk.modules.email.domain.exception.EmailSendFailedException;
import com.gresk.modules.email.domain.exception.GmailHistoryExpiredException;
import com.gresk.modules.email.domain.exception.GmailNotConnectedException;
import com.gresk.modules.email.domain.exception.GmailUnavailableException;
import com.gresk.modules.email.domain.model.valueobject.EmailContent;
import com.gresk.modules.email.domain.model.valueobject.GmailTokens;
import com.gresk.modules.email.domain.model.valueobject.IncomingEmail.AttachmentRef;
import com.gresk.modules.email.domain.model.valueobject.IncomingEmail;
import com.gresk.modules.email.domain.model.valueobject.MailLabel;
import com.gresk.modules.email.domain.port.out.EmailSenderPort.OutgoingEmail;
import com.gresk.modules.email.domain.port.out.EmailSenderPort;
import com.gresk.modules.email.domain.port.out.GmailMailboxPort;
import com.gresk.shared.domain.FileUpload;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.serverError;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static com.gresk.modules.email.EmailFixtures.LABEL;
import static com.gresk.modules.email.EmailFixtures.TOKENS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Los adaptadores de Google contra un servidor simulado: qué piden, qué entienden y en qué convierten cada error. */
class GmailAdaptersTest {

    private static final WireMockServer GOOGLE = new WireMockServer(options().dynamicPort());
    private static final String ME = "/gmail/v1/users/me";

    private final GmailProperties properties = new GmailProperties("client", "secret", "https://api.example.com/callback", GOOGLE.baseUrl() + "/",
            GOOGLE.baseUrl() + "/token", Duration.ofSeconds(1), Duration.ofMillis(500), "projects/x/topics/y", "", "", "");
    private final GmailClients clients = new GmailClients(properties);
    private final GmailCalls calls = new GmailCalls(CircuitBreakerRegistry.of(CircuitBreakerConfig.custom().minimumNumberOfCalls(5).slidingWindowSize(10)
            .recordExceptions(GmailUnavailableException.class).build()), RetryRegistry.of(RetryConfig.custom().maxAttempts(2).waitDuration(Duration.ofMillis(1))
            .retryExceptions(GmailUnavailableException.class).ignoreExceptions(GmailHistoryExpiredException.class).build()));
    private final GmailMailboxAdapter mailbox = new GmailMailboxAdapter(properties, clients, calls, new GmailMessageReader());
    private final GmailAuthorizationAdapter authorization = new GmailAuthorizationAdapter(properties, clients, calls);
    private final GmailEmailSenderAdapter sender = new GmailEmailSenderAdapter(clients, calls);

    @BeforeAll
    static void start() {
        GOOGLE.start();
    }

    @AfterAll
    static void stop() {
        GOOGLE.stop();
    }

    @BeforeEach
    void reset() {
        GOOGLE.resetAll();
    }

    @Test
    void leeUnMensajeConTextoYFicherosPeroSinLosLogosDeLaFirma() {
        answer("/messages/m1", """
                {"id": "m1", "threadId": "t1", "labelIds": ["INBOX"], "internalDate": "1764583200000", "payload": {"mimeType": "multipart/mixed",
                 "headers": [{"name": "From", "value": "\\"Sala Apolo\\" <sala@example.com>"}, {"name": "To", "value": "promo@example.com, otra@example.com"},
                             {"name": "Subject", "value": "Rider"}, {"name": "Message-ID", "value": "<1@x>"}, {"name": "Message-ID", "value": "<2@x>"}],
                 "parts": [{"mimeType": "multipart/alternative", "filename": "", "parts": [
                              {"mimeType": "text/plain", "filename": "", "body": {"data": "SG9sYQ"}}, {"mimeType": "text/html", "filename": "", "body": {"data": "PGI-SG9sYTwvYj4"}}]},
                           {"mimeType": "image/png", "filename": "logo.png", "headers": [{"name": "Content-ID", "value": "<logo>"}], "body": {"attachmentId": "a0"}},
                           {"partId": "2", "mimeType": "application/pdf", "filename": "rider.pdf", "body": {"attachmentId": "a1"}}]}}""");

        IncomingEmail email = mailbox.read(TOKENS, "m1").orElseThrow();

        assertThat(email.content()).isEqualTo(new EmailContent("sala@example.com", "Sala Apolo", List.of("promo@example.com", "otra@example.com"), "Rider",
                "Hola", "<b>Hola</b>", email.content().headers(), List.of("rider.pdf")));
        assertThat(email.content().header("message-id")).isEqualTo("<1@x>");
        assertThat(email.receivedAt()).isEqualTo(Instant.ofEpochMilli(1764583200000L));
        assertThat(email.sentByPromoter()).isFalse();
        assertThat(email.attachments()).containsExactly(new AttachmentRef("2", "a1", "rider.pdf", "application/pdf"));
        GOOGLE.verify(getRequestedFor(urlPathEqualTo(ME + "/messages/m1")).withHeader("Authorization", equalTo("Bearer access")));
    }

    @Test
    void losBorradoresNoSonCorreoYLosEnviadosSonDeLaPromotora() {
        answer("/messages/borrador", "{\"id\": \"b\", \"labelIds\": [\"DRAFT\"]}");
        answer("/messages/enviado", "{\"id\": \"e\", \"labelIds\": [\"SENT\"], \"payload\": {\"mimeType\": \"text/plain\"}}");

        assertThat(mailbox.read(TOKENS, "borrador")).isEmpty();
        assertThat(mailbox.read(TOKENS, "enviado").orElseThrow().sentByPromoter()).isTrue();
        assertThat(mailbox.read(TOKENS, "borrado-entretanto")).isEmpty();
    }

    @Test
    void delHistorialSoloSalenLasConversacionesConLaEtiquetaYSinRepetidos() {
        GOOGLE.stubFor(get(urlPathEqualTo(ME + "/history")).willReturn(okJson("""
                {"historyId": "110", "nextPageToken": "p2", "history": [
                  {"messagesAdded": [{"message": {"id": "m1", "threadId": "t1", "labelIds": ["INBOX", "Label_7"]}}]}, {"id": "5"},
                  {"messagesAdded": [{"message": {"id": "personal", "threadId": "t2", "labelIds": ["INBOX"]}}]},
                  {"messagesAdded": [{"message": {"id": "personal2", "threadId": "t2"}}, {"message": {"id": "borrado", "threadId": "t3"}}]}]}""")));
        GOOGLE.stubFor(get(urlPathEqualTo(ME + "/history")).withQueryParam("pageToken", equalTo("p2")).willReturn(okJson("""
                {"historyId": "120", "history": [
                  {"messagesAdded": [{"message": {"id": "m1", "threadId": "t1", "labelIds": ["Label_7"]}}, {"message": {"id": "respuesta", "threadId": "t1", "labelIds": ["SENT"]}}]},
                  {"labelsAdded": [{"message": {"id": "etiquetado"}, "labelIds": ["Label_7"]}, {"message": {"id": "otro"}, "labelIds": ["STARRED"]}]}]}""")));
        answer("/threads/t1", "{\"messages\": [{\"labelIds\": [\"Label_7\"]}, {\"labelIds\": [\"SENT\"]}]}");
        answer("/threads/t2", "{\"messages\": [{\"labelIds\": [\"INBOX\"]}]}");

        assertThat(mailbox.changesSince(TOKENS, 100, "Label_7")).isEqualTo(new GmailMailboxPort.Changes(List.of("m1", "respuesta", "etiquetado"), 120L));
        GOOGLE.verify(1, getRequestedFor(urlPathEqualTo(ME + "/threads/t2")).withQueryParam("fields", equalTo("messages/labelIds")));
        GOOGLE.verify(0, getRequestedFor(urlPathMatching(ME + "/messages/.*")));
    }

    @Test
    void elHistorialCaducadoNoSeReintenta() {
        assertThatThrownBy(() -> mailbox.changesSince(TOKENS, 1, "Label_7")).isInstanceOf(GmailHistoryExpiredException.class);
        GOOGLE.verify(1, getRequestedFor(urlPathEqualTo(ME + "/history")));
    }

    @Test
    void lasDemasLecturas() {
        answer("/profile", "{\"emailAddress\": \"promo@example.com\", \"historyId\": \"7\"}");
        answer("/messages", "{\"messages\": [{\"id\": \"m2\"}, {\"id\": \"m1\"}]}");
        answer("/messages/m1/attachments/a1", "{\"data\": \"SG9sYQ\"}");
        GOOGLE.stubFor(post(urlPathEqualTo(ME + "/watch")).willReturn(okJson("{\"expiration\": \"1764583200000\"}")));
        GOOGLE.stubFor(post(urlPathEqualTo(ME + "/stop")).willReturn(aResponse().withStatus(204)));

        assertThat(mailbox.profile(TOKENS)).isEqualTo(new GmailMailboxPort.Profile("promo@example.com", 7L));
        assertThat(mailbox.recentMessageIds(TOKENS, "Label_7", 2)).containsExactly("m2", "m1");
        assertThat(mailbox.download(TOKENS, "m1", "a1")).asString().isEqualTo("Hola");
        assertThat(mailbox.watch(TOKENS)).contains(Instant.ofEpochMilli(1764583200000L));
        mailbox.stopWatch(TOKENS);
        GOOGLE.verify(getRequestedFor(urlPathEqualTo(ME + "/messages")).withQueryParam("labelIds", equalTo("Label_7")));
        GOOGLE.verify(postRequestedFor(urlPathEqualTo(ME + "/watch")).withRequestBody(containing("projects/x/topics/y")));
    }

    @Test
    void lasEtiquetasSonLasDeLaPromotoraPorNombre() {
        answer("/labels", """
                {"labels": [{"id": "INBOX", "name": "INBOX", "type": "system"}, {"id": "Label_8", "name": "salas", "type": "user"},
                            {"id": "Label_7", "name": "Conciertos", "type": "user"}]}""");
        assertThat(mailbox.labels(TOKENS)).containsExactly(LABEL, new MailLabel("Label_8", "salas"));
    }

    @Test
    void unFalloPasajeroSeReintentaYSiSigueSeDejaDeLlamar() {
        GOOGLE.stubFor(get(urlPathEqualTo(ME + "/profile")).willReturn(serverError().withBody("detalle interno")));
        for (int i = 0; i < 4; i++) {
            assertThatThrownBy(() -> mailbox.profile(TOKENS)).isInstanceOf(GmailUnavailableException.class).hasMessageNotContaining("interno");
        }
        GOOGLE.verify(5, getRequestedFor(urlPathEqualTo(ME + "/profile")));
    }

    @Test
    void distingueHaberPerdidoElPermisoDeLlamarDemasiado() {
        GOOGLE.stubFor(get(urlPathEqualTo(ME + "/profile")).willReturn(aResponse().withStatus(401)));
        assertThatThrownBy(() -> mailbox.profile(TOKENS)).isInstanceOf(GmailNotConnectedException.class);
        for (String reason : List.of("insufficientPermissions", "rateLimitExceeded")) {
            GOOGLE.stubFor(get(urlPathEqualTo(ME + "/profile")).willReturn(aResponse().withStatus(403).withHeader("Content-Type", "application/json")
                    .withBody("{\"error\": {\"code\": 403, \"errors\": [{\"reason\": \"" + reason + "\"}]}}")));
            assertThatThrownBy(() -> mailbox.profile(TOKENS))
                    .isInstanceOf(reason.startsWith("rate") ? GmailUnavailableException.class : GmailNotConnectedException.class);
        }
    }

    @Test
    void unaRespuestaLentaNoSeEspera() {
        GOOGLE.stubFor(get(urlPathEqualTo(ME + "/profile")).willReturn(okJson("{}").withFixedDelay(1500)));
        assertThatThrownBy(() -> mailbox.profile(TOKENS)).isInstanceOf(GmailUnavailableException.class);
    }

    @Test
    void elPermisoSePideParaLeerYEnviarYSeCanjeaYRenueva() {
        assertThat(authorization.authorizationUrl("estado")).contains("state=estado", "access_type=offline", "prompt=consent", "gmail.readonly", "gmail.send")
                .doesNotContain("mail.google.com", "gmail.modify");
        token(okJson("{\"access_token\": \"a1\", \"refresh_token\": \"r1\", \"expires_in\": 3600}"));
        GmailTokens tokens = authorization.exchange("codigo");
        assertThat(tokens.refreshToken()).isEqualTo("r1");
        token(okJson("{\"access_token\": \"a2\"}"));
        assertThat(authorization.refresh(tokens)).isEqualTo(new GmailTokens("a2", "r1", null));
        assertThatThrownBy(() -> authorization.exchange("sin-credencial-duradera")).isInstanceOf(GmailNotConnectedException.class);
    }

    @Test
    void unPermisoRetiradoNoEsUnaCaidaDeGoogle() {
        token(aResponse().withStatus(400).withHeader("Content-Type", "application/json").withBody("{\"error\": \"invalid_grant\"}"));
        assertThatThrownBy(() -> authorization.refresh(TOKENS)).isInstanceOf(GmailNotConnectedException.class);
        token(aResponse().withStatus(400).withHeader("Content-Type", "application/json").withBody("{\"error\": \"invalid_client\"}"));
        assertThatThrownBy(() -> authorization.refresh(TOKENS)).isInstanceOf(GmailUnavailableException.class);
    }

    @Test
    void laRespuestaVaEnSuHiloConSusCabecerasYSusFicheros() throws Exception {
        GOOGLE.stubFor(post(urlPathEqualTo(ME + "/messages/send")).willReturn(okJson("{\"id\": \"s1\", \"threadId\": \"t1\"}")));

        EmailSenderPort.SentEmail sent = sender.send(TOKENS, "promo@example.com", new OutgoingEmail("sala@example.com", "Cañas", "Mañana", "t1", "<1@x>", "<0@x>",
                List.of(new FileUpload("rider.pdf", null, "%PDF".getBytes()))));

        JsonNode request = new ObjectMapper().readTree(GOOGLE.getAllServeEvents().getFirst().getRequest().getBodyAsString());
        MimeMessage mime = new MimeMessage(null, new ByteArrayInputStream(Base64.getUrlDecoder().decode(request.get("raw").asText())));
        assertThat(request.get("threadId").asText()).isEqualTo("t1");
        assertThat(mime.getSubject()).isEqualTo("Cañas");
        assertThat(mime.getHeader("References", null)).isEqualTo("<0@x> <1@x>");
        assertThat(((MimeMultipart) mime.getContent()).getCount()).isEqualTo(2);
        assertThat(sent).isEqualTo(new EmailSenderPort.SentEmail("s1", "t1", mime.getMessageID()));
    }

    @Test
    void unEnvioQueFallaNoSeRepite() {
        OutgoingEmail email = new OutgoingEmail("sala@example.com", "Hola", "Hola", null, null, null, List.of());
        GOOGLE.stubFor(post(urlPathEqualTo(ME + "/messages/send")).willReturn(serverError()));
        assertThatThrownBy(() -> sender.send(TOKENS, null, email)).isInstanceOf(EmailSendFailedException.class);
        GOOGLE.verify(1, postRequestedFor(urlPathEqualTo(ME + "/messages/send")));
        assertThatThrownBy(() -> sender.send(TOKENS, null, new OutgoingEmail("no es <una dirección", "Hola", "Hola", null, null, null, List.of())))
                .isInstanceOf(EmailSendFailedException.class);
    }

    private static void answer(String path, String json) {
        GOOGLE.stubFor(get(urlPathEqualTo(ME + path)).willReturn(okJson(json)));
    }

    private static void token(ResponseDefinitionBuilder response) {
        GOOGLE.stubFor(post(urlPathEqualTo("/token")).willReturn(response));
    }
}
