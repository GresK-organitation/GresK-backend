package com.gresk.modules.contract.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

/** Contratos y riders: enlaces compartidos, propiedad de las lecturas y que lo editado se guarde. */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
class ContractRiderAccessIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    // Promotoras de la semilla V9
    private static final UUID OWNER = UUID.fromString("11111111-1111-1111-1111-111111111101");
    private static final UUID OTHER = UUID.fromString("11111111-1111-1111-1111-111111111102");

    private static final UUID ARTIST         = UUID.fromString("c0000000-0000-0000-0000-000000000001");
    private static final UUID FOREIGN_ARTIST = UUID.fromString("c0000000-0000-0000-0000-000000000002");

    @Autowired private MockMvc mvc;

    @org.springframework.test.context.bean.override.mockito.MockitoBean
    private com.gresk.modules.email.domain.port.out.EmailSenderPort emailSender;
    @org.springframework.test.context.bean.override.mockito.MockitoBean
    private com.gresk.shared.domain.port.out.FileStoragePort fileStorage;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private JdbcTemplate jdbc;

    @BeforeEach
    void setUp() {
        artist(ARTIST, OWNER, "Banda propia");
        artist(FOREIGN_ARTIST, OTHER, "Banda ajena");
    }

    @Test
    @DisplayName("Guardar conserva Parte A y datos incompletos, y permite vaciar campos")
    void updateKeepsEverythingAndCanClear() throws Exception {
        String id = createContract();

        send(put("/api/v1/contracts/" + id), OWNER, """
                {"partyA":{"name":"Mi Promotora","taxId":"B1"},
                 "partyB":{"email":"manager@test.com"},
                 "perfShowTime":"22:00",
                 "paymentTerms":[{"percentage":50,"description":"Anticipo","method":"Transferencia","paid":false}],
                 "jurisdiction":"Madrid"}""", 200);

        JsonNode saved = json(get("/api/v1/contracts/" + id), OWNER);
        assertThat(saved.at("/partyA/name").asText()).isEqualTo("Mi Promotora");
        assertThat(saved.at("/partyB/email").asText()).isEqualTo("manager@test.com");   // sin nombre
        assertThat(saved.at("/performanceDetails/showTime").asText()).isEqualTo("22:00"); // sin sala ni fecha
        assertThat(saved.at("/paymentTerms/0/description").asText()).isEqualTo("Anticipo"); // sin importe
        assertThat(saved.get("jurisdiction").asText()).isEqualTo("Madrid");

        send(put("/api/v1/contracts/" + id), OWNER, "{\"jurisdiction\":\"\"}", 200);

        JsonNode cleared = json(get("/api/v1/contracts/" + id), OWNER);
        assertThat(cleared.get("jurisdiction").isNull()).isTrue();
        assertThat(cleared.get("paymentTerms")).isEmpty();
        assertThat(cleared.at("/partyA/name").asText()).isEqualTo("Mi Promotora");       // no enviada: se conserva
    }

    @Test
    @DisplayName("No se puede vincular el artista de otra promotora")
    void cannotLinkForeignArtist() throws Exception {
        String id = createContract();
        send(put("/api/v1/contracts/" + id), OWNER, "{\"linkedArtistId\":\"" + FOREIGN_ARTIST + "\"}", 422);
    }

    @Test
    @DisplayName("Crear desde plantilla guarda país y residencia de la Parte A")
    void fromTemplateKeepsCountry() throws Exception {
        JsonNode created = objectMapper.readTree(send(post("/api/v1/contracts/from-template"), OWNER,
                "{\"type\":\"PERFORMANCE\",\"partyAName\":\"P\",\"partyACountry\":\"FR\",\"partyATaxResident\":false}", 201));
        assertThat(created.at("/partyA/country").asText()).isEqualTo("FR");
        assertThat(created.at("/partyA/taxResident").asBoolean()).isFalse();
    }

    @Test
    @DisplayName("El enlace público no enseña borradores y, ya enviado, se abre sin cuenta y sin datos internos")
    void publicContractLink() throws Exception {
        String id = createContract();
        String token = objectMapper.readTree(send(post("/api/v1/contracts/" + id + "/share-link"), OWNER, null, 200))
                .get("shareToken").asText();

        assertThat(anonymousStatus("/api/v1/contracts/public/" + token)).isEqualTo(404);

        send(post("/api/v1/contracts/" + id + "/send"), OWNER, null, 200);
        var response = mvc.perform(get("/api/v1/contracts/public/" + token)).andReturn().getResponse();
        assertThat(response.getStatus()).isEqualTo(200);
        JsonNode body = objectMapper.readTree(response.getContentAsString());
        assertThat(body.has("referenceNumber")).isTrue();
        for (String internal : List.of("id", "shareToken", "linkedArtistId", "linkedShowId", "signedPdfAssetId")) {
            assertThat(body.has(internal)).as(internal).isFalse();
        }
    }

    @Test
    @DisplayName("El enlace del rider se abre sin cuenta; el resto sigue cerrado")
    void publicRiderLink() throws Exception {
        String id = createRider("/api/v1/riders");
        String base = "/api/v1/riders/" + id;
        String token = objectMapper.readTree(send(post(base + "/share-link"), OWNER, null, 200)).get("shareToken").asText();
        assertThat(anonymousStatus(base + "/public/" + token)).isEqualTo(200);
        assertThat(anonymousStatus(base + "/public/otro")).isEqualTo(404);
        assertThat(anonymousStatus(base)).isEqualTo(403);
    }

    @Test
    @DisplayName("Otra promotora no lee riders, PDFs, listas ni checklists ajenos")
    void otherPromoterCannotRead() throws Exception {
        String rider = createRider("/api/v1/riders");
        UUID event = event();

        for (String url : List.of("/api/v1/riders/" + rider, "/api/v1/riders/" + rider + "/pdf")) {
            send(get(url), OWNER, null, 200);
            send(get(url), OTHER, null, 403);
        }
        String byArtist = "/api/v1/artists/" + ARTIST + "/riders";
        assertThat(json(get(byArtist), OWNER)).isNotEmpty();
        send(get(byArtist), OTHER, null, 404);
        send(get("/api/v1/events/" + event + "/checklist"), OTHER, null, 403);
        send(post("/api/v1/riders/" + rider + "/archive"), OTHER, null, 403);
    }

    @Test
    @DisplayName("Un rider reúne técnico y hospitalidad; vacía campos, se archiva y genera PDF")
    void unifiedRider() throws Exception {
        String rider = createRider("/api/v1/riders");
        String base = "/api/v1/riders/" + rider;
        addItem(rider, "BACKLINE", "Batería", 1);
        addItem(rider, "CATERING", "Agua", 12);
        send(put(base), OWNER, """
                {"soundCheckNotes":"Sin público","hospitalityNotes":"Sin frutos secos",
                 "stageDimensions":{"widthMeters":8,"depthMeters":6,"hasDrumRiser":true},
                 "stageElements":[{"type":"DRUM_KIT","xPercent":50,"yPercent":80,"rotationDegrees":0}],
                 "staff":[{"role":"FOH","name":"Alex"}]}""", 200);
        JsonNode saved = json(get(base), OWNER);
        assertThat(saved.get("lineItems")).hasSize(2);
        assertThat(saved.get("hospitalityNotes").asText()).isEqualTo("Sin frutos secos");
        send(get(base + "/pdf"), OWNER, null, 200);

        send(put(base), OWNER, "{\"name\":\"Gira\"}", 200);
        JsonNode cleared = json(get(base), OWNER);
        assertThat(cleared.get("soundCheckNotes").isNull()).isTrue();
        assertThat(cleared.get("hospitalityNotes").isNull()).isTrue();
        assertThat(cleared.get("staff")).hasSize(1);   // no enviado: se conserva

        send(post(base + "/publish"), OWNER, null, 200);
        send(post(base + "/archive"), OWNER, null, 200);
        assertThat(json(get(base), OWNER).get("archived").asBoolean()).isTrue();
        send(post("/api/v1/events/" + event() + "/rider"), OWNER, "{\"riderId\":\"" + rider + "\"}", 422);
        send(post(base + "/restore"), OWNER, null, 200);
    }

    @Test
    @DisplayName("El checklist avisa de los cambios del rider y se actualiza sin perder lo confirmado")
    void checklistSync() throws Exception {
        String rider = createRider("/api/v1/riders");
        String drums = addItem(rider, "BACKLINE", "Batería", 1);
        String water = addItem(rider, "CATERING", "Agua", 6);
        send(put("/api/v1/riders/" + rider), OWNER, "{\"stageDimensions\":{\"widthMeters\":8,\"depthMeters\":6}}", 200);
        send(post("/api/v1/riders/" + rider + "/publish"), OWNER, null, 200);
        UUID event = event();
        String url = "/api/v1/events/" + event + "/checklist";
        send(post("/api/v1/events/" + event + "/rider"), OWNER, "{\"riderId\":\"" + rider + "\"}", 201);
        for (JsonNode entry : json(get(url), OWNER).get("items")) {
            send(patch(url + "/" + entry.get("entryId").asText() + "/confirm"), OWNER, null, 200);
        }
        assertThat(json(get(url), OWNER).at("/changes/added")).isEmpty();

        send(put("/api/v1/riders/" + rider + "/line-items/" + water), OWNER,
                "{\"category\":\"CATERING\",\"description\":\"Agua\",\"quantity\":12,\"required\":true}", 200);
        addItem(rider, "LIGHTING", "Focos", 4);

        JsonNode outdated = json(get(url), OWNER);
        assertThat(outdated.at("/changes/added/0").asText()).isEqualTo("Focos");
        assertThat(outdated.at("/changes/changed/0").asText()).isEqualTo("Agua");

        JsonNode synced = objectMapper.readTree(send(put(url), OWNER, null, 200));
        assertThat(synced.get("items")).hasSize(3);
        for (JsonNode entry : synced.get("items")) {
            boolean unchanged = entry.get("description").asText().equals("Batería");
            assertThat(entry.get("confirmed").asBoolean()).as(entry.get("description").asText()).isEqualTo(unchanged);
        }
        assertThat(json(get(url), OWNER).at("/changes/changed")).isEmpty();

        send(delete("/api/v1/riders/" + rider + "/line-items/" + drums), OWNER, null, 204);
        assertThat(json(get(url), OWNER).at("/changes/removed/0").asText()).isEqualTo("Batería");
        assertThat(objectMapper.readTree(send(put(url), OWNER, null, 200)).get("items")).hasSize(2);
        send(put(url), OTHER, null, 403);
    }

    @Test
    @DisplayName("Las plantillas de rider traen apartado técnico y de hospitalidad")
    void riderTemplates() throws Exception {
        for (String template : List.of("rock-band", "dj-set", "acoustic-duo")) {
            JsonNode rider = objectMapper.readTree(send(post("/api/v1/riders/from-template"), OWNER,
                    "{\"template\":\"" + template + "\",\"artistId\":\"" + ARTIST + "\",\"name\":\"T\"}", 201));
            assertThat(rider.get("lineItems").findValuesAsText("category")).contains("CATERING").containsAnyOf("BACKLINE", "SOUND_PA");
        }
    }

    @Test
    @DisplayName("Editar una cláusula propia guarda también categoría, tipos y jurisdicción")
    void clauseUpdateSavesAllFields() throws Exception {
        String id = objectMapper.readTree(send(post("/api/v1/clause-templates"), OWNER, """
                {"category":"CUSTOM","title":"A","contentTemplate":"texto","applicableTypes":["PERFORMANCE"]}""", 201))
                .get("id").asText();

        send(put("/api/v1/clause-templates/" + id), OWNER, """
                {"category":"PAYMENT","title":"B","contentTemplate":"otro","applicableTypes":["TICKETING"],
                 "jurisdictionScope":"FR"}""", 200);

        JsonNode saved = null;
        for (JsonNode c : json(get("/api/v1/clause-templates"), OWNER)) {
            if (id.equals(c.get("id").asText())) saved = c;
        }
        assertThat(saved).isNotNull();
        assertThat(saved.get("category").asText()).isEqualTo("PAYMENT");
        assertThat(saved.at("/applicableTypes/0").asText()).isEqualTo("TICKETING");
        assertThat(saved.get("jurisdictionScope").asText()).isEqualTo("FR");
    }

    @Test
    @DisplayName("Los listados traen lo que pinta la pantalla y solo lo propio")
    void lists() throws Exception {
        String rider = createRider("/api/v1/riders");
        String contract = createContract();
        send(put("/api/v1/contracts/" + contract), OWNER,
                "{\"linkedArtistId\":\"" + ARTIST + "\",\"perfEventDate\":\"2027-05-01\"}", 200);

        assertThat(json(get("/api/v1/riders"), OWNER).findValuesAsText("id")).contains(rider);
        assertThat(json(get("/api/v1/riders"), OTHER).findValuesAsText("id")).doesNotContain(rider);

        JsonNode summary = null;
        for (JsonNode c : json(get("/api/v1/contracts"), OWNER)) {
            if (contract.equals(c.get("id").asText())) summary = c;
        }
        assertThat(summary).isNotNull();
        assertThat(summary.get("linkedArtistId").asText()).isEqualTo(ARTIST.toString());
        assertThat(summary.get("perfEventDate").asText()).isEqualTo("2027-05-01");
    }

    @Test
    @DisplayName("Los datos de empresa se guardan por promotora y las contrapartes anteriores se reutilizan")
    void companyProfileAndCounterparties() throws Exception {
        send(put("/api/v1/contracts/company-profile"), OWNER,
                "{\"name\":\"Mi Promotora SL\",\"taxId\":\"B1\",\"country\":\"es\"}", 200);
        assertThat(json(get("/api/v1/contracts/company-profile"), OWNER).get("country").asText()).isEqualTo("ES");
        send(get("/api/v1/contracts/company-profile"), OTHER, null, 204);

        String contract = createContract();
        send(put("/api/v1/contracts/" + contract), OWNER, "{\"partyB\":{\"name\":\"Agencia Reutilizable\",\"taxId\":\"B9\"}}", 200);
        assertThat(json(get("/api/v1/contracts/counterparties"), OWNER).findValuesAsText("name")).contains("Agencia Reutilizable");
        assertThat(json(get("/api/v1/contracts/counterparties"), OTHER).findValuesAsText("name")).doesNotContain("Agencia Reutilizable");
    }

    @Test
    @DisplayName("Un contrato enviado vuelve a borrador guardando la versión, y todo queda en el historial")
    void reopenKeepsHistory() throws Exception {
        String base = "/api/v1/contracts/" + createContract();
        send(post(base + "/reopen"), OWNER, null, 422);
        send(put(base), OWNER, "{\"jurisdiction\":\"Madrid\"}", 200);
        send(post(base + "/send"), OWNER, null, 200);
        send(post(base + "/reopen"), OTHER, null, 403);
        send(post(base + "/reopen"), OWNER, null, 200);
        assertThat(json(get(base), OWNER).get("status").asText()).isEqualTo("DRAFT");
        send(put(base), OWNER, "{\"jurisdiction\":\"Valencia\"}", 200);

        assertThat(json(get(base + "/versions"), OWNER).findValuesAsText("changeSummary"))
                .contains("Enviado, antes de volver a borrador");
        assertThat(json(get(base + "/audit-trail"), OWNER).findValuesAsText("action"))
                .contains("CREATED", "MARKED_SENT", "REOPENED");
    }

    @Test
    @DisplayName("El contrato guarda su aspecto: cambiar la marca no toca los que ya existen")
    void brandingIsCopiedIntoContracts() throws Exception {
        UUID firstLogo = uploadLogo(OWNER, 200);
        send(put("/api/v1/contracts/branding"), OWNER, "{\"accentColor\":\"#ff3b00\",\"footerText\":\"Pie propio\"}", 200);
        String id = createContract();
        JsonNode layout = json(get("/api/v1/contracts/" + id), OWNER).get("layout");
        assertThat(layout.get("logoId").asText()).isEqualTo(firstLogo.toString());
        assertThat(layout.get("accentColor").asText()).isEqualTo("#FF3B00");
        assertThat(layout.get("footer").asText()).isEqualTo("Pie propio");

        UUID secondLogo = uploadLogo(OWNER, 200);
        assertThat(secondLogo).isNotEqualTo(firstLogo);
        assertThat(json(get("/api/v1/contracts/" + id), OWNER).at("/layout/logoId").asText()).isEqualTo(firstLogo.toString());
        send(get("/api/v1/contracts/logos/" + firstLogo), OTHER, null, 404);

        // Un logo ajeno no se puede poner en un contrato, y un fichero que no es imagen no entra.
        String foreign = "{\"layout\":{\"logoId\":\"" + uploadLogo(OTHER, 200) + "\"}}";
        send(put("/api/v1/contracts/" + id), OWNER, foreign, 422);
        var fake = new org.springframework.mock.web.MockMultipartFile("file", "x.png", "image/png", "<svg/>".getBytes());
        var request = multipart("/api/v1/contracts/branding/logo").file(fake);
        send(request, OWNER, null, 422);
    }

    @Test
    @DisplayName("El PDF y el enlace público sustituyen los datos entre corchetes")
    void tokensAreResolved() throws Exception {
        uploadLogo(OWNER, 200);
        String id = createContract();
        send(put("/api/v1/contracts/" + id), OWNER, """
                {"partyB":{"name":"Agencia Sur"},"perfVenue":"Sala Apolo","perfEventDate":"2027-05-01","feeAmount":1500,
                 "linkedArtistId":"%s",
                 "paymentTerms":[{"percentage":100,"description":"Pago","method":"Transferencia","paid":false}],
                 "clauses":[{"order":1,"title":"Objeto","content":"[Artista] actúa en [Recinto] el [Fecha de la actuación] por [Caché]. [Hora]"}],
                 "layout":{"intro":"Con [Contraparte].","logoPosition":"RIGHT","logoSize":"LARGE"}}""".formatted(ARTIST), 200);
        send(get("/api/v1/contracts/" + id + "/pdf"), OWNER, null, 200);
        String token = objectMapper.readTree(send(post("/api/v1/contracts/" + id + "/share-link"), OWNER, null, 200))
                .get("shareToken").asText();
        send(post("/api/v1/contracts/" + id + "/send"), OWNER, null, 200);

        JsonNode shared = objectMapper.readTree(mvc.perform(get("/api/v1/contracts/public/" + token))
                .andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8));
        assertThat(shared.at("/clauses/0/content").asText())
                .startsWith("Banda propia actúa en Sala Apolo el 1 de mayo de 2027 por 1.500,00")
                .endsWith("________");
        assertThat(shared.at("/look/intro").asText()).isEqualTo("Con Agencia Sur.");
        assertThat(shared.at("/look/logoPosition").asText()).isEqualTo("RIGHT");
    }

    @Test
    @DisplayName("Plantillas: las de sistema se usan pero no se tocan; las propias son de cada promotora")
    void blueprints() throws Exception {
        JsonNode system = null;
        for (JsonNode b : json(get("/api/v1/contract-blueprints"), OWNER)) {
            if (b.get("system").asBoolean() && b.get("type").asText().equals("PERFORMANCE")) system = b;
        }
        assertThat(system).isNotNull();
        assertThat(system.get("clauses")).hasSizeGreaterThan(3);
        String body = "{\"type\":\"PERFORMANCE\",\"name\":\"Mía\",\"clauses\":[{\"title\":\"A\",\"content\":\"b\"}],"
                + "\"paymentTerms\":[{\"percentage\":100,\"description\":\"P\",\"method\":\"T\",\"paid\":false}]}";
        send(put("/api/v1/contract-blueprints/" + system.get("id").asText()), OWNER, body, 403);
        send(delete("/api/v1/contract-blueprints/" + system.get("id").asText()), OWNER, null, 403);

        String mine = objectMapper.readTree(send(post("/api/v1/contract-blueprints"), OWNER, body, 201)).get("id").asText();
        assertThat(json(get("/api/v1/contract-blueprints"), OTHER).findValuesAsText("id")).doesNotContain(mine);
        send(get("/api/v1/contract-blueprints/" + mine), OTHER, null, 403);
        send(delete("/api/v1/contract-blueprints/" + mine), OTHER, null, 403);
        send(delete("/api/v1/contract-blueprints/" + mine), OWNER, null, 204);
    }

    @Test
    @DisplayName("Un enlace público caduca, registra las visitas y se puede revocar")
    void shareLinksExpireAndCount() throws Exception {
        for (boolean isRider : new boolean[]{false, true}) {
            String base = isRider ? "/api/v1/riders/" + createRider("/api/v1/riders") : "/api/v1/contracts/" + createContract();
            if (!isRider) send(post(base + "/send"), OWNER, null, 200);
            String token = objectMapper.readTree(send(post(base + "/share-link"), OWNER, null, 200)).get("shareToken").asText();
            String id = base.substring(base.lastIndexOf('/') + 1);
            String url = isRider ? "/api/v1/riders/" + id + "/public/" + token : "/api/v1/contracts/public/" + token;

            JsonNode info = json(get(base + "/share-link"), OWNER);
            assertThat(info.get("expiresAt").isNull()).isFalse();   // 30 días por defecto
            assertThat(info.get("viewCount").asInt()).isZero();
            assertThat(anonymousStatus(url)).isEqualTo(200);
            assertThat(anonymousStatus(url)).isEqualTo(200);
            assertThat(json(get(base + "/share-link"), OWNER).get("viewCount").asInt()).isEqualTo(2);
            send(get(base + "/share-link"), OTHER, null, 403);
            send(delete(base + "/share-link"), OTHER, null, 403);

            jdbc.update("UPDATE share_links SET expires_at = now() - interval '1 minute' WHERE token = ?", token);
            assertThat(anonymousStatus(url)).isEqualTo(404);
            String renewed = objectMapper.readTree(send(post(base + "/share-link"), OWNER, "{\"expiresInDays\":7}", 200))
                    .get("shareToken").asText();
            assertThat(renewed).isNotEqualTo(token);

            send(delete(base + "/share-link"), OWNER, null, 204);
            assertThat(anonymousStatus(url.replace(token, renewed))).isEqualTo(404);
            assertThat(json(get(base + "/share-link"), OWNER).get("token").isNull()).isTrue();
        }
    }

    @Test
    @DisplayName("Subir el PDF firmado marca el contrato como firmado y se puede descargar")
    void signedPdf() throws Exception {
        org.mockito.Mockito.when(fileStorage.signedDownloadUrl(org.mockito.ArgumentMatchers.anyString(),
                        org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.any()))
                .thenReturn(new com.gresk.shared.domain.port.out.FileStoragePort.SignedUrl("https://s3.test/x", java.time.Instant.now()));
        String base = "/api/v1/contracts/" + createContract();
        var pdf = new org.springframework.mock.web.MockMultipartFile("file", "f.pdf", "application/pdf",
                "%PDF-1.7\n1 0 obj<<>>endobj\n%%EOF".getBytes());
        var fake = new org.springframework.mock.web.MockMultipartFile("file", "f.pdf", "application/pdf", "<html>".getBytes());

        send(multipart(base + "/signed-pdf").file(pdf), OWNER, null, 422);   // borrador
        send(post(base + "/send"), OWNER, null, 200);
        send(multipart(base + "/signed-pdf").file(fake), OWNER, null, 422);
        send(multipart(base + "/signed-pdf").file(pdf), OTHER, null, 403);
        send(get(base + "/signed-pdf"), OWNER, null, 404);
        send(multipart(base + "/signed-pdf").file(pdf), OWNER, null, 200);

        assertThat(json(get(base), OWNER).get("status").asText()).isEqualTo("SIGNED");
        assertThat(json(get(base + "/signed-pdf"), OWNER).get("url").asText()).isEqualTo("https://s3.test/x");
        send(get(base + "/signed-pdf"), OTHER, null, 403);
        assertThat(json(get(base + "/audit-trail"), OWNER).findValuesAsText("action")).contains("SIGNED", "SIGNED_PDF_UPLOADED");
    }

    @Test
    @DisplayName("Enviar por Gmail adjunta PDF y enlace, y solo cambia el estado si el correo sale")
    void sendByEmail() throws Exception {
        String base = "/api/v1/contracts/" + createContract();
        String body = "{\"to\":\"manager@test.com\",\"subject\":\"Contrato\",\"message\":\"Hola\",\"attachPdf\":true,\"includeLink\":true}";
        send(post(base + "/email"), OWNER, body.replace("manager@test.com", "a@b.com, c@d.com"), 400);
        send(post(base + "/email"), OWNER, body.replace("true", "false"), 422);
        send(post(base + "/email"), OTHER, body, 403);

        org.mockito.Mockito.when(emailSender.send(org.mockito.ArgumentMatchers.any()))
                .thenThrow(new com.gresk.modules.email.domain.exception.GmailNotConnectedException("Conecta tu Gmail"));
        send(post(base + "/email"), OWNER, body, 409);
        assertThat(json(get(base), OWNER).get("status").asText()).isEqualTo("DRAFT");
        assertThat(json(get(base + "/share-link"), OWNER).get("token").isNull()).isTrue();

        org.mockito.Mockito.reset(emailSender);
        send(post(base + "/email"), OWNER, body, 200);
        var sent = org.mockito.ArgumentCaptor.forClass(com.gresk.modules.email.domain.port.out.EmailSenderPort.OutgoingEmail.class);
        org.mockito.Mockito.verify(emailSender).send(sent.capture());
        assertThat(sent.getValue().to()).isEqualTo("manager@test.com");
        assertThat(sent.getValue().attachments()).hasSize(1);
        assertThat(sent.getValue().body()).startsWith("Hola").contains("/contracts/public/");
        assertThat(json(get(base), OWNER).get("status").asText()).isEqualTo("SENT");

        String rider = createRider("/api/v1/riders");
        org.mockito.Mockito.reset(emailSender);
        send(post("/api/v1/riders/" + rider + "/email"), OTHER, body, 403);
        send(post("/api/v1/riders/" + rider + "/email"), OWNER, body, 204);
        var riderMail = org.mockito.ArgumentCaptor.forClass(com.gresk.modules.email.domain.port.out.EmailSenderPort.OutgoingEmail.class);
        org.mockito.Mockito.verify(emailSender).send(riderMail.capture());
        assertThat(riderMail.getValue().body()).contains("/riders/public/").contains("?riderId=" + rider);
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private String createContract() throws Exception {
        return objectMapper.readTree(send(post("/api/v1/contracts"), OWNER, "{\"type\":\"PERFORMANCE\"}", 201))
                .get("id").asText();
    }

    private String createRider(String base) throws Exception {
        return objectMapper.readTree(send(post(base), OWNER,
                "{\"artistId\":\"" + ARTIST + "\",\"name\":\"Rider\"}", 201)).get("id").asText();
    }

    private String addItem(String rider, String category, String description, int quantity) throws Exception {
        return objectMapper.readTree(send(post("/api/v1/riders/" + rider + "/line-items"), OWNER,
                "{\"category\":\"" + category + "\",\"description\":\"" + description + "\",\"quantity\":"
                        + quantity + ",\"required\":true}", 201)).get("id").asText();
    }

    private UUID event() {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO events (id, title, promoter_id, status, event_date) VALUES (?, 'Bolo', ?, 'PUBLISHED', now())",
                id, OWNER);
        return id;
    }

    private UUID uploadLogo(UUID promoter, int expected) throws Exception {
        var image = new java.awt.image.BufferedImage(120, 40, java.awt.image.BufferedImage.TYPE_INT_RGB);
        var bytes = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(image, "png", bytes);
        var file = new org.springframework.mock.web.MockMultipartFile("file", "logo.png", "image/png", bytes.toByteArray());
        return UUID.fromString(objectMapper.readTree(send(multipart("/api/v1/contracts/branding/logo").file(file),
                promoter, null, expected)).get("logoId").asText());
    }

    private JsonNode json(MockHttpServletRequestBuilder request, UUID promoter) throws Exception {
        return objectMapper.readTree(send(request, promoter, null, 200));
    }

    private String send(MockHttpServletRequestBuilder request, UUID promoter, String body, int expected) throws Exception {
        request.with(authentication(new UsernamePasswordAuthenticationToken(
                promoter.toString(), null, List.of(new SimpleGrantedAuthority("ROLE_PROMOTER")))));
        if (body != null) request.contentType("application/json").content(body);
        var response = mvc.perform(request).andReturn().getResponse();
        assertThat(response.getStatus()).as(response.getContentAsString()).isEqualTo(expected);
        return response.getContentType() != null && response.getContentType().contains("pdf")
                ? "" : response.getContentAsString();
    }

    private int anonymousStatus(String url) throws Exception {
        return mvc.perform(get(url)).andReturn().getResponse().getStatus();
    }

    private void artist(UUID id, UUID promoter, String name) {
        jdbc.update("INSERT INTO artists (id, promoter_id, name, origin, contact, fee) VALUES (?, ?, ?, 'Madrid, ES', 'a@test.com', '1') ON CONFLICT (id) DO NOTHING",
                id, promoter, name);
    }
}
