package com.gresk.modules.artist.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.modules.artist.application.port.in.documents.CheckDocumentExpiryUseCase;
import com.gresk.modules.artist.application.port.in.metrics.CollectArtistMetricsUseCase;
import com.gresk.modules.artist.application.port.in.metrics.CollectArtistTractionUseCase;
import com.gresk.modules.artist.application.port.in.metrics.PurgeArtistSnapshotsUseCase;
import com.gresk.support.AbstractIntegrationTest;
import com.gresk.support.Concurrently;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;

import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.gresk.support.Callers.image;
import static com.gresk.support.Callers.json;
import static com.gresk.support.Callers.promoter;
import static com.gresk.support.ExternalServices.HTTP;
import static com.gresk.support.ExternalServices.SMTP;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/** Todo lo que una promotora hace con su artista, por HTTP y contra PostgreSQL. */
class ArtistWorkflowIT extends AbstractIntegrationTest {

    /** Promotoras de los datos de prueba (db/test-data). */
    private static final UUID PROMOTER = UUID.fromString("11111111-1111-1111-1111-111111111101");
    private static final UUID OTHER = UUID.fromString("11111111-1111-1111-1111-111111111102");
    private static final String ARTISTS = "/api/v1/artists";
    private static final String ALERTS = "/api/v1/promoter/document-expiry-alerts";

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private CheckDocumentExpiryUseCase checkDocuments;
    @Autowired private CollectArtistMetricsUseCase collectMetrics;
    @Autowired private CollectArtistTractionUseCase collectTraction;
    @Autowired private PurgeArtistSnapshotsUseCase purgeSnapshots;

    private String name;
    private String artist;

    @BeforeEach
    void crearArtista() throws Exception {
        name = "Banda " + UUID.randomUUID();
        artist = ARTISTS + "/" + create(name, "").get("id").asText();
    }

    @Test
    @DisplayName("Se da de alta con foto, se consulta, cambia de estado y se borra")
    void fichaDelArtista() throws Exception {
        String other = "Dúo " + UUID.randomUUID();
        String spotifyId = UUID.randomUUID().toString().substring(0, 22);
        JsonNode created = create(other, """
                , "fee": "800–1.200€", "followers": "12k", "tags": ["fiable"], "instagramUrl": "https://instagram.com/duo",
                "spotifyArtistId": "%s", "spotifyName": "Dúo", "spotifyImageUrl": "https://i.scdn.co/duo", "spotifyGenres": ["indie"]"""
                .formatted(spotifyId));
        String url = ARTISTS + "/" + created.get("id").asText();

        assertThat(created.get("genres")).hasSize(2);
        assertThat(created.get("feeMin").decimalValue()).isEqualByComparingTo("800");
        assertThat(created.get("imageUrl").asText()).contains("test/asset");
        assertThat(created.get("spotifyLinked").asBoolean()).isTrue();
        assertThat(created.get("summary").isNull()).isTrue();
        assertThat(expect(get(url), 200).get("spotifyArtistId").asText()).isEqualTo(spotifyId);
        assertThat(expect(sending(patch(url + "/status"), "{\"status\": \"CONFIRMED\"}"), 200).get("status").asText())
                .isEqualTo("CONFIRMED");

        expect(delete(url), 204);
        assertThat(expect(get(url), 404).get("code").asText()).isEqualTo("ARTIST_NOT_FOUND");
    }

    @Test
    @DisplayName("No admite dos artistas con el mismo contacto ni datos incompletos")
    void altaNoValida() throws Exception {
        assertThat(expect(artistForm(sheet(name, "")), 409).get("code").asText()).isEqualTo("ARTIST_ALREADY_EXISTS");
        assertThat(expect(artistForm("{}"), 400).get("code").asText()).isEqualTo("VALIDATION_FAILED");
    }

    @Test
    @DisplayName("Nada de un artista de otra promotora se puede ver ni cambiar: siempre 404")
    void artistaAjeno() throws Exception {
        String member = artist + "/band-members/" + expect(sending(post(artist + "/band-members"), "{\"name\": \"Nora\"}"), 201).get("id").asText();
        String contact = "{\"name\": \"Marta\", \"role\": \"MANAGEMENT\", \"phone\": \"600\"}";
        String manager = artist + "/roster/" + expect(sending(post(artist + "/roster"), contact), 201).get("id").asText();
        String asset = artist + "/epk/" + upload().get("id").asText();
        for (MockHttpServletRequestBuilder request : new MockHttpServletRequestBuilder[]{
                get(artist), delete(artist), sending(patch(artist + "/status"), "{\"status\": \"CONFIRMED\"}"),
                get(artist + "/explore-profile"), get(artist + "/spotify-metrics"), get(artist + "/riders"),
                sending(put(artist + "/explore-profile"), "{}"), get(artist + "/traction"), get(artist + "/tour-history"),
                get(artist + "/band-members"), sending(post(artist + "/band-members"), "{\"name\": \"Intruso\"}"),
                sending(put(member + "/documents"), document("PASSPORT", LocalDate.now())),
                get(artist + "/roster"), sending(post(artist + "/roster"), contact), sending(put(manager), contact), post(manager + "/deactivate"),
                get(artist + "/epk"), post(asset + "/archive"), multipart(asset + "/versions").file(pdf()),
                sending(post(asset + "/share-link"), "{\"expiresInHours\": 1}"),
                multipart(artist + "/epk").file(pdf()).file(json("data", "{\"type\": \"DOSSIER\", \"label\": \"Dosier\"}"))}) {
            expectAs(OTHER, request, 404);
        }
    }

    @Test
    @DisplayName("Lo de un artista no se puede tocar desde la dirección de otro, aunque los dos sean míos")
    void artistaEquivocado() throws Exception {
        String asset = upload().get("id").asText();
        String link = expect(sending(post(artist + "/epk/" + asset + "/share-link"), "{\"expiresInHours\": 1}"), 201).get("id").asText();
        String second = ARTISTS + "/" + create("Segunda " + UUID.randomUUID(), "").get("id").asText();

        assertThat(expect(post(second + "/epk/" + asset + "/archive"), 404).get("code").asText()).isEqualTo("EPK_ASSET_NOT_FOUND");
        expect(post(second + "/epk/share-link/" + link + "/revoke"), 404);
        expect(post(artist + "/epk/share-link/" + link + "/revoke"), 204);
    }

    @Test
    @DisplayName("Descargar a la vez no se salta el máximo de descargas del enlace")
    void descargasSimultaneas() throws Exception {
        String url = artist + "/epk/" + upload().get("id").asText() + "/share-link";
        String download = expect(sending(post(url), "{\"expiresInHours\": 1, \"maxDownloads\": 2}"), 201).get("publicUrl").asText();

        Callable<Integer> open = () -> mvc.perform(get(download)).andReturn().getResponse().getStatus();
        assertThat(Concurrently.run(Collections.nCopies(6, open))).containsOnly(302, 410).filteredOn(status -> status == 302).hasSize(2);
    }

    @Test
    @DisplayName("Una promotora no puede tener dos artistas con el mismo perfil de Spotify; otra promotora sí puede vincularlo")
    void spotifyYaVinculado() throws Exception {
        String spotify = ", \"spotifyArtistId\": \"" + UUID.randomUUID().toString().substring(0, 22) + "\"";
        create("Primera " + UUID.randomUUID(), spotify);
        assertThat(expect(artistForm(sheet("Copia " + UUID.randomUUID(), spotify)), 409).get("code").asText())
                .isEqualTo("SPOTIFY_PROFILE_ALREADY_LINKED");
        mvc.perform(artistForm(sheet("Otra " + UUID.randomUUID(), spotify)).with(promoter(OTHER))).andExpect(MockMvcResultMatchers.status().isCreated());
    }

    @Test
    @DisplayName("Editar la ficha cambia todos sus datos y, sin foto nueva, conserva la que tenía")
    void editar() throws Exception {
        JsonNode before = create("Antes " + UUID.randomUUID(), ", \"tags\": [\"uno\", \"dos\"]");
        String url = ARTISTS + "/" + before.get("id").asText();
        String contact = UUID.randomUUID() + "@example.com";
        String data = """
                {"name": "Después", "origin": "Madrid, ES", "genres": ["INDIE", "PUNK"], "bio": "Nueva", "status": "CONFIRMED",
                 "fee": "900 €", "tags": ["dos", "tres"], "contact": "%s", "instagramUrl": "https://instagram.com/despues"}""".formatted(contact);

        expect(multipart(HttpMethod.PUT, url).file(json("data", data)), 200);

        JsonNode after = expect(get(url), 200);
        assertThat(after.get("name").asText()).isEqualTo("Después");
        assertThat(after.get("genres").toString()).contains("INDIE", "PUNK").doesNotContain("ROCK");
        assertThat(after.get("tags").toString()).contains("dos", "tres").doesNotContain("uno");
        assertThat(after.get("feeMin").asInt()).isEqualTo(900);
        assertThat(after.get("contact").asText()).isEqualTo(contact);
        assertThat(after.get("imageUrl")).isEqualTo(before.get("imageUrl"));
        mvc.perform(multipart(HttpMethod.PUT, url).file(json("data", data)).with(promoter(OTHER))).andExpect(MockMvcResultMatchers.status().isNotFound());
        assertThat(expect(multipart(HttpMethod.PUT, url).file(json("data", "{}")), 400).get("code").asText()).isNotBlank();
    }

    @Test
    @DisplayName("Se borran las mediciones de hace más de un año")
    void purgaDeMediciones() throws Exception {
        for (String table : List.of("artist_metrics_snapshot", "artist_traction_snapshot")) {
            for (int days : new int[]{400, 10}) {
                jdbc.update("INSERT INTO " + table + " (id, artist_id, snapshot_date, created_at) VALUES (?, ?::uuid, ?, now())",
                        UUID.randomUUID(), id(artist), LocalDate.now().minusDays(days));
            }
        }
        purgeSnapshots.execute();
        assertThat(snapshots("artist_metrics_snapshot", id(artist))).isEqualTo(1);
        assertThat(snapshots("artist_traction_snapshot", id(artist))).isEqualTo(1);
    }

    @Test
    @DisplayName("El dosier guarda versiones y se comparte con un enlace que se agota o se revoca")
    void dosierDePrensa() throws Exception {
        JsonNode asset = expect(multipart(artist + "/epk").file(pdf())
                .file(json("data", "{\"type\": \"DOSSIER\", \"label\": \"Dosier 2026\"}")), 201);
        String url = artist + "/epk/" + asset.get("id").asText();
        assertThat(asset.at("/versions/0/downloadUrl").asText()).contains("test/asset");

        expect(multipart(url + "/versions").file(pdf()), 201);
        JsonNode listed = expect(get(artist + "/epk"), 200);
        assertThat(listed).hasSize(1);
        assertThat(listed.at("/0/versions").findValuesAsText("versionNumber")).containsExactly("1", "2");

        JsonNode once = expect(sending(post(url + "/share-link"), "{\"expiresInHours\": 24, \"maxDownloads\": 1}"), 201);
        assertThat(once.get("versionNumber").asInt()).isEqualTo(2);
        MockHttpServletResponse download = mvc.perform(get(once.get("publicUrl").asText())).andReturn().getResponse();
        assertThat(download.getStatus()).isEqualTo(302);
        assertThat(download.getHeader("Location")).contains("test/asset");
        assertThat(publicCode(once)).isEqualTo("EPK_SHARE_LINK_EXPIRED");

        JsonNode revoked = expect(sending(post(url + "/share-link"), "{\"expiresInHours\": 24, \"versionNumber\": 1}"), 201);
        expect(post(artist + "/epk/share-link/" + revoked.get("id").asText() + "/revoke"), 204);
        assertThat(publicCode(revoked)).isEqualTo("EPK_SHARE_LINK_REVOKED");

        expect(post(url + "/archive"), 204);
        assertThat(expect(multipart(url + "/versions").file(pdf()), 409).get("code").asText()).isEqualTo("EPK_ASSET_ARCHIVED");
    }

    @Test
    @DisplayName("El equipo de representación se añade, se edita y se desactiva sin borrarlo")
    void equipoDeRepresentacion() throws Exception {
        JsonNode added = expect(sending(post(artist + "/roster"), """
                {"name": "Marta", "role": "MANAGEMENT", "phone": "+34600000000", "email": "marta@example.com",
                 "billingIban": "ES00", "primary": true}"""), 201);
        String url = artist + "/roster/" + added.get("id").asText();

        JsonNode edited = expect(sending(put(url), """
                {"name": "Marta P.", "role": "BOOKING_AGENT", "phone": "+34600000001", "primary": false, "active": true}"""), 200);
        assertThat(edited.get("name").asText()).isEqualTo("Marta P.");
        assertThat(edited.get("role").asText()).isEqualTo("BOOKING_AGENT");
        assertThat(edited.get("email").isNull()).isTrue();

        assertThat(expect(post(url + "/deactivate"), 200).get("active").asBoolean()).isFalse();
        assertThat(expect(get(artist + "/roster"), 200).at("/0/active").asBoolean()).isFalse();
    }

    @Test
    @DisplayName("Un documento a punto de caducar avisa una sola vez, y el aviso se marca como leído")
    void documentosPorCaducar() throws Exception {
        JsonNode member = expect(sending(post(artist + "/band-members"), "{\"name\": \"Nora\", \"roleInBand\": \"Batería\"}"), 201);
        String documents = artist + "/band-members/" + member.get("id").asText() + "/documents";
        expect(sending(put(documents), document("PASSPORT", LocalDate.now(ZoneId.of("Europe/Madrid")).plusDays(30))), 200);
        expect(sending(put(documents), document("NATIONAL_ID", LocalDate.now().plusYears(3))), 200);
        assertThat(expect(get(artist + "/band-members"), 200).at("/0/documents")).hasSize(2);

        checkDocuments.execute();
        checkDocuments.execute();

        assertThat(alertsOf(member)).isEqualTo(1);
        JsonNode alert = null;
        for (JsonNode candidate : alerts()) {
            if (candidate.get("bandMemberId").equals(member.get("id"))) alert = candidate;
        }
        assertThat(alert).isNotNull();
        assertThat(alert.get("documentType").asText()).isEqualTo("PASSPORT");
        assertThat(alert.get("bandMemberName").asText()).isEqualTo("Nora");
        assertThat(alert.get("artistName").asText()).isEqualTo(name);
        assertThat(alert.get("message").asText()).isEqualTo("El pasaporte de Nora caduca en 30 días.");
        String email = jdbc.queryForObject("SELECT email FROM promoters WHERE id = ?", String.class, PROMOTER);
        assertThat(SMTP.getReceivedMessages()).as("el aviso va a su promotora")
                .anySatisfy(message -> assertThat(message.getAllRecipients()[0]).hasToString(email));
        assertThat(expect(patch(ALERTS + "/" + alert.get("id").asText() + "/read"), 200).get("read").asBoolean()).isTrue();
        checkDocuments.execute();
        assertThat(alertsOf(member)).as("leerlo no hace que se vuelva a avisar").isEqualTo(1);
    }

    @Test
    @DisplayName("Los jobs guardan las métricas de Spotify y la tracción de Bandsintown")
    void metricas() throws Exception {
        assertThat(expect(get(artist + "/spotify-metrics"), 404).get("code").asText()).isEqualTo("ARTIST_METRICS_NOT_FOUND");
        assertThat(expect(get(artist + "/traction"), 404).get("code").asText()).isEqualTo("ARTIST_TRACTION_NOT_FOUND");
        String spotifyId = UUID.randomUUID().toString().substring(0, 22);
        String linked = ARTISTS + "/" + create("Enlazada " + UUID.randomUUID(), ", \"spotifyArtistId\": \"" + spotifyId + "\"").get("id").asText();
        HTTP.stubFor(com.github.tomakehurst.wiremock.client.WireMock.post(urlPathEqualTo("/spotify/token"))
                .willReturn(okJson("{\"access_token\": \"t\", \"expires_in\": 3600}")));
        stubGet("/spotify/artists/" + spotifyId, "{\"popularity\": 41, \"followers\": {\"total\": 900}, \"name\": \"X\"}");
        stubGet("/spotify/artists/" + spotifyId + "/albums",
                "{\"total\": 7, \"items\": [{\"id\": \"a\", \"name\": \"LP\", \"release_date\": \"2026-05\", \"release_date_precision\": \"month\"}]}");
        stubGet("/bandsintown/artists/" + name.replace(" ", "%20"), "{\"tracker_count\": \"1500\", \"upcoming_event_count\": \"4\"}");

        collectMetrics.execute();
        collectTraction.execute();
        collectMetrics.execute();   // el mismo día no se mide dos veces
        collectTraction.execute();
        assertThat(snapshots("artist_metrics_snapshot", id(linked))).isEqualTo(1);
        assertThat(snapshots("artist_traction_snapshot", id(artist))).isEqualTo(1);

        JsonNode metrics = expect(get(linked + "/spotify-metrics"), 200);
        assertThat(metrics.get("spotifyPopularity").asInt()).isEqualTo(41);
        assertThat(metrics.get("spotifyFollowers").asInt()).isEqualTo(900);
        assertThat(metrics.get("lastReleaseDate").asText()).isEqualTo("2026-05-01");
        assertThat(metrics.get("totalReleases").asInt()).isEqualTo(7);
        JsonNode traction = expect(get(artist + "/traction"), 200);
        assertThat(traction.get("bandsintownFollowers").asInt()).isEqualTo(1500);
        assertThat(traction.get("bandsintownUpcomingShows").asInt()).isEqualTo(4);
    }

    @Test
    @DisplayName("El historial suma lo pagado por las entradas y resta el caché del contrato firmado")
    void historialDeGiras() throws Exception {
        UUID event = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO events (id, title, promoter_id, status, event_date, venue_name_snapshot, venue_city_snapshot, amount, currency,
                                    total_capacity, available_capacity)
                VALUES (?, 'Fin de gira', ?, 'FINISHED', '2026-03-10T20:00:00Z', 'Sala Apolo', 'Barcelona', 20, 'EUR', 100, 99)""", event, PROMOTER);
        jdbc.update("INSERT INTO event_artists (event_id, position, artist_id) VALUES (?, 0, ?::uuid)", event, id(artist));
        UUID fan = UUID.randomUUID();
        jdbc.update("INSERT INTO accounts (id, email, password_hash, status) VALUES (?, ?, 'x', 'ACTIVE')", fan, fan + "@example.com");
        jdbc.update("INSERT INTO users (id, account_id, email, name, city) VALUES (?, ?, ?, 'Fan', 'Barcelona')", fan, fan, fan + "@example.com");
        UUID ticket = UUID.randomUUID();
        jdbc.update("INSERT INTO tickets (id, user_id, event_id, qr_code, status, purchased_at, price_paid) VALUES (?, ?, ?, ?, 'USED', now(), 18)",
                ticket, fan, event, ticket.toString());
        UUID foreign = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO events (id, title, promoter_id, status, event_date, amount, currency, total_capacity, available_capacity)
                VALUES (?, 'De otra promotora', ?, 'FINISHED', '2026-04-10T20:00:00Z', 20, 'EUR', 100, 100)""", foreign, OTHER);
        jdbc.update("INSERT INTO event_artists (event_id, position, artist_id) VALUES (?, 0, ?::uuid)", foreign, id(artist));
        contract(event, "DRAFT", "99");
        contract(event, "SIGNED", "10");

        JsonNode history = expect(get(artist + "/tour-history"), 200);
        assertThat(history).hasSize(1);
        JsonNode entry = history.get(0);

        assertThat(entry.get("eventTitle").asText()).isEqualTo("Fin de gira");
        assertThat(entry.get("eventDate").asText()).isEqualTo("2026-03-10");
        assertThat(entry.get("ticketsSold").asInt()).isEqualTo(1);
        assertThat(entry.get("grossRevenue").decimalValue()).isEqualByComparingTo("18");
        assertThat(entry.get("feePaid").decimalValue()).isEqualByComparingTo("10");
        assertThat(entry.get("estimatedMargin").decimalValue()).isEqualByComparingTo("8");
        assertThat(entry.get("contractStatus").asText()).isEqualTo("SIGNED");
    }

    @Test
    @DisplayName("Los riders de un artista salen en su ficha")
    void ridersDelArtista() throws Exception {
        expect(sending(post("/api/v1/riders"), "{\"artistId\": \"" + id(artist) + "\", \"name\": \"Rider de gira\"}"), 201);

        assertThat(expect(get(artist + "/riders"), 200).at("/content/0/name").asText()).isEqualTo("Rider de gira");
    }

    // ── Ayudas ───────────────────────────────────────────────────────────────

    private JsonNode create(String artistName, String extra) throws Exception {
        MockHttpServletResponse response = mvc.perform(artistForm(sheet(artistName, extra)).with(promoter(PROMOTER)))
                .andReturn().getResponse();
        JsonNode body = mapper.readTree(response.getContentAsString(StandardCharsets.UTF_8));
        assertThat(response.getStatus()).as("%s", body).isEqualTo(201);
        assertThat(response.getHeader("Location")).isEqualTo(ARTISTS + "/" + body.get("id").asText());
        return body;
    }

    private static MockHttpServletRequestBuilder artistForm(String data) {
        return multipart(ARTISTS).file(json("data", data)).file(image("image"));
    }

    private static String sheet(String artistName, String extra) {
        return """
                {"name": "%s", "origin": "Girona, ES", "genres": ["ROCK", "INDIE"], "bio": "Bio", "status": "AVAILABLE",
                 "contact": "%s"%s}""".formatted(artistName, artistName, extra);
    }

    private static MockMultipartFile pdf() {
        return new MockMultipartFile("file", "dosier.pdf", "application/pdf", "%PDF-1.4 dosier".getBytes(StandardCharsets.US_ASCII));
    }

    private static String document(String type, LocalDate expiry) {
        return "{\"documentType\": \"%s\", \"documentNumber\": \"X123\", \"issuingCountry\": \"ES\", \"expiryDate\": \"%s\"}"
                .formatted(type, expiry);
    }

    private JsonNode alerts() throws Exception {
        return expect(get(ALERTS).param("size", "100"), 200).get("content");
    }

    private JsonNode upload() throws Exception {
        return expect(multipart(artist + "/epk").file(pdf()).file(json("data", "{\"type\": \"DOSSIER\", \"label\": \"Dosier\"}")), 201);
    }

    private int snapshots(String table, String artistId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + table + " WHERE artist_id = ?::uuid", Integer.class, artistId);
    }

    private int alertsOf(JsonNode member) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM document_expiry_alert WHERE band_member_id = ?::uuid", Integer.class,
                member.get("id").asText());
    }

    private void contract(UUID event, String status, String fee) {
        jdbc.update("""
                INSERT INTO contracts (id, promoter_id, type, reference_number, status, linked_event_id, fee_amount)
                VALUES (?, ?, 'PERFORMANCE', ?, ?, ?, ?::numeric)""",
                UUID.randomUUID(), PROMOTER, UUID.randomUUID().toString().substring(0, 18), status, event, fee);
    }

    private static void stubGet(String path, String body) {
        HTTP.stubFor(com.github.tomakehurst.wiremock.client.WireMock.get(urlPathEqualTo(path)).willReturn(okJson(body)));
    }

    private static String id(String artistUrl) {
        return artistUrl.substring(artistUrl.lastIndexOf('/') + 1);
    }

    private String publicCode(JsonNode link) throws Exception {
        MockHttpServletResponse response = mvc.perform(get(link.get("publicUrl").asText())).andReturn().getResponse();
        assertThat(response.getStatus()).isEqualTo(410);
        return mapper.readTree(response.getContentAsString(StandardCharsets.UTF_8)).get("code").asText();
    }

    private static MockHttpServletRequestBuilder sending(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).characterEncoding(StandardCharsets.UTF_8).content(body);
    }

    private JsonNode expect(MockHttpServletRequestBuilder request, Integer status) throws Exception {
        return expectAs(PROMOTER, request, status);
    }

    /** @param status {@code null} para cualquier 2xx */
    private JsonNode expectAs(UUID who, MockHttpServletRequestBuilder request, Integer status) throws Exception {
        MockHttpServletResponse response = mvc.perform(request.with(promoter(who))).andReturn().getResponse();
        String body = response.getContentAsString(StandardCharsets.UTF_8);
        if (status == null) assertThat(response.getStatus()).as(body).isBetween(200, 299);
        else assertThat(response.getStatus()).as(body).isEqualTo(status);
        return mapper.readTree(body.isEmpty() ? "null" : body);
    }
}
