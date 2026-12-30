package com.gresk.modules.contract.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.support.CommunityIntegrationTest;
import com.gresk.support.Concurrently;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.stream.IntStream;

import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/** Del borrador al contrato firmado y archivado, por HTTP y contra PostgreSQL. */
class ContractLifecycleIT extends CommunityIntegrationTest {

    private static final String CONTRACTS = "/api/v1/contracts";
    private static final String CLAUSES = "/api/v1/clause-templates";

    private static final String FULL = """
            {"partyA":{"name":"Mi Promotora SL","taxId":"B1","address":"Calle 1","signatoryName":"Ana","signatoryRole":"Gerente",
                       "email":"ana@example.com","country":"ES","taxResident":true},
             "partyB":{"name":"Agencia Sur","taxId":"X9","email":"sur@example.com","country":"FR","taxResident":false},
             "perfVenue":"Sala Apolo","perfEventDate":"2027-05-01","perfDurationMinutes":90,"perfShowTime":"21:30",
             "feeAmount":1500.50,"feeCurrency":"EUR",
             "paymentTerms":[{"percentage":40,"description":"Anticipo","method":"Transferencia","paid":false},
                             {"percentage":60,"description":"Resto","method":"Transferencia","paid":true}],
             "withholdingTax":{"type":"IRNR_NON_RESIDENT","ratePercentage":19,"taxBase":1500.50,"withheldAmount":285.10,"exemptionReason":"Convenio"},
             "clauses":[{"order":1,"title":"Objeto","content":"Actuación"},{"order":2,"title":"Pago","content":"Según calendario"}],
             "jurisdiction":"Barcelona","contractCity":"Girona","contractDate":"2027-01-10",
             "layout":{"title":"Contrato","intro":"Reunidos","footer":"Pie","logoPosition":"CENTER","logoSize":"SMALL","accentColor":"#112233","pageNumbers":true}}""";

    @Test
    @DisplayName("Se guarda y se lee todo el contenido, y el número lleva el año y va seguido")
    void contenido() throws Exception {
        UUID owner = newPromoter();
        JsonNode first = expect(send(post(CONTRACTS), "{\"type\":\"PERFORMANCE\",\"partyAName\":\"Mi Promotora\"}", owner), 201);
        assertThat(first.get("status").asText()).isEqualTo("DRAFT");
        assertThat(first.get("referenceNumber").asText()).matches("GRK-20\\d\\d-001");
        assertThat(first.get("currentVersionNumber").asInt()).isEqualTo(1);
        assertThat(first.get("linkStatus").asText()).isEqualTo("UNASSIGNED");
        assertThat(create(owner).get("referenceNumber").asText()).endsWith("-002");

        String url = url(first);
        expect(send(put(url), FULL, owner), 200);
        JsonNode read = expect(by(get(url), owner), 200);
        assertThat(read.at("/partyA/signatoryRole").asText()).isEqualTo("Gerente");
        assertThat(read.at("/partyB/country").asText()).isEqualTo("FR");
        assertThat(read.at("/partyB/taxResident").asBoolean()).isFalse();
        assertThat(read.at("/performanceDetails/durationMinutes").asInt()).isEqualTo(90);
        assertThat(read.get("feeAmount").decimalValue()).isEqualByComparingTo(new BigDecimal("1500.50"));
        assertThat(read.get("paymentTerms").findValuesAsText("description")).containsExactly("Anticipo", "Resto");
        assertThat(read.at("/paymentTerms/1/paid").asBoolean()).isTrue();
        assertThat(read.at("/withholdingTax/type").asText()).isEqualTo("IRNR_NON_RESIDENT");
        assertThat(read.at("/withholdingTax/withheldAmount").decimalValue()).isEqualByComparingTo(new BigDecimal("285.10"));
        assertThat(read.get("clauses").findValuesAsText("title")).containsExactly("Objeto", "Pago");
        assertThat(read.get("contractDate").asText()).isEqualTo("2027-01-10");
        assertThat(read.at("/layout/logoPosition").asText()).isEqualTo("CENTER");
        assertThat(read.at("/layout/accentColor").asText()).isEqualTo("#112233");
    }

    @Test
    @DisplayName("Borrador, enviado, firmado y archivado; lo que no toca da 422 y un firmado no se edita")
    void estados() throws Exception {
        String url = url(create(PROMOTER));
        for (String early : List.of("/sign", "/archive", "/reopen")) {
            assertThat(problem(mine(post(url + early)), 422)).isEqualTo("INVALID_CONTRACT_STATUS_TRANSITION");
        }
        assertThat(expect(mine(post(url + "/send")), 200).get("status").asText()).isEqualTo("SENT");
        assertThat(problem(mine(post(url + "/send")), 422)).isEqualTo("INVALID_CONTRACT_STATUS_TRANSITION");
        assertThat(problem(send(put(url), FULL), 422)).isEqualTo("INVALID_CONTRACT_STATUS_TRANSITION");
        assertThat(expect(mine(post(url + "/sign")), 200).get("status").asText()).isEqualTo("SIGNED");
        for (String late : List.of("/send", "/sign", "/cancel", "/reopen")) {
            assertThat(problem(mine(post(url + late)), 422)).isEqualTo("INVALID_CONTRACT_STATUS_TRANSITION");
        }
        assertThat(problem(send(put(url), FULL), 422)).isEqualTo("INVALID_CONTRACT_STATUS_TRANSITION");
        assertThat(expect(mine(post(url + "/archive")), 200).get("status").asText()).isEqualTo("ARCHIVED");

        String cancelled = url(create(PROMOTER));
        assertThat(expect(mine(post(cancelled + "/cancel")), 200).get("status").asText()).isEqualTo("CANCELLED");
        assertThat(problem(mine(post(cancelled + "/send")), 422)).isEqualTo("INVALID_CONTRACT_STATUS_TRANSITION");

        assertThat(actions(url)).containsExactly("ARCHIVED", "SIGNED", "MARKED_SENT", "CREATED");
        assertThat(actions(cancelled)).containsExactly("CANCELLED", "CREATED");
    }

    @Test
    @DisplayName("La copia es un borrador con el mismo contenido y número propio, sin enlace ni PDF firmado")
    void copia() throws Exception {
        String url = url(create(PROMOTER));
        expect(send(put(url), FULL), 200);
        expect(mine(post(url + "/send")), 200);
        expect(mine(post(url + "/share-link")), 200);
        JsonNode original = expect(mine(get(url)), 200);

        JsonNode copy = expect(mine(post(url + "/clone")), 201);
        assertThat(copy.get("id").asText()).isNotEqualTo(original.get("id").asText());
        assertThat(copy.get("referenceNumber").asText()).isNotEqualTo(original.get("referenceNumber").asText());
        assertThat(copy.get("status").asText()).isEqualTo("DRAFT");
        assertThat(copy.get("shareToken").isNull()).isTrue();
        assertThat(actions(url(copy))).containsExactly("CLONED");
        for (String same : List.of("type", "partyA", "partyB", "performanceDetails", "paymentTerms", "clauses", "jurisdiction", "layout")) {
            assertThat(copy.get(same)).as(same).isEqualTo(original.get(same));
        }
    }

    @Test
    @DisplayName("Las versiones se numeran, la última es la actual y guardan cómo estaba")
    void versiones() throws Exception {
        String url = url(create(PROMOTER));
        expect(send(put(url), FULL), 200);
        JsonNode first = expect(send(post(url + "/versions"), "{\"changeSummary\":\"Primera\"}"), 201);
        assertThat(first.get("versionNumber").asInt()).isEqualTo(2);
        expect(send(put(url), FULL.replace("1500.50", "1800").replace("Agencia Sur", "Agencia Norte")), 200);
        expect(mine(post(url + "/versions")), 201);

        JsonNode versions = items(expect(mine(get(url + "/versions")), 200));
        assertThat(versions.findValuesAsText("versionNumber")).containsExactly("3", "2");
        assertThat(versions.findValuesAsText("status")).containsExactly("CURRENT", "SUPERSEDED");
        JsonNode read = versions.get(1);
        assertThat(read.at("/partyB/name").asText()).isEqualTo("Agencia Sur");
        assertThat(read.at("/performanceDetails/venue").asText()).isEqualTo("Sala Apolo");
        assertThat(read.at("/performanceDetails/eventDate").asText()).isEqualTo("2027-05-01");
        assertThat(read.get("clauses")).hasSize(2);
        assertThat(read.get("paymentTerms")).hasSize(2);
        assertThat(read.at("/withholdingTax/type").asText()).isEqualTo("IRNR_NON_RESIDENT");
        assertThat(read.get("contractCity").asText()).isEqualTo("Girona");
        assertThat(read.get("contractDate").asText()).isEqualTo("2027-01-10");
        assertThat(expect(mine(get(url)), 200).get("currentVersionNumber").asInt()).isEqualTo(3);
        assertThat(actions(url)).contains("VERSION_CREATED");
    }

    @Test
    @DisplayName("Se vincula a una producción, se marca como general y se desvincula en cualquier estado")
    void vinculos() throws Exception {
        String url = url(create(PROMOTER));
        expect(mine(post(url + "/send")), 200);
        expect(mine(post(url + "/sign")), 200);
        UUID show = UUID.fromString(expect(send(post("/api/v1/shows"), "{\"name\":\"Bolo\",\"scheduledDate\":\"" + Instant.now().plus(Duration.ofDays(60)) + "\"}"), 201)
                .get("id").asText());

        JsonNode linked = expect(send(put(url + "/link"), "{\"showId\":\"" + show + "\"}"), 200);
        assertThat(linked.get("linkedShowId").asText()).isEqualTo(show.toString());
        assertThat(linked.get("linkStatus").asText()).isEqualTo("LINKED");
        JsonNode general = expect(send(put(url + "/link"), "{\"general\":true}"), 200);
        assertThat(general.get("linkedShowId").isNull()).isTrue();
        assertThat(general.get("linkStatus").asText()).isEqualTo("GENERAL");
        assertThat(expect(mine(delete(url + "/linked-event")), 200).get("linkStatus").asText()).isEqualTo("UNASSIGNED");

        assertThat(problem(send(put(url + "/link"), "{}"), 422)).isEqualTo("INVALID_LINK_REQUEST");
        assertThat(problem(send(put(url + "/link"), "{\"showId\":\"" + UUID.randomUUID() + "\"}"), 422)).isEqualTo("CONTRACT_SHOW_NOT_OWNED");
        String draft = url(create(PROMOTER));
        assertThat(problem(send(put(draft), "{\"linkedEventId\":\"" + UUID.randomUUID() + "\"}"), 422)).isEqualTo("CONTRACT_EVENT_NOT_OWNED");
        assertThat(problem(send(put(draft), "{\"linkedRiderId\":\"" + UUID.randomUUID() + "\"}"), 422)).isEqualTo("CONTRACT_LINK_NOT_OWNED");
    }

    @Test
    @DisplayName("Al firmar una actuación vinculada a un concierto se apunta en la agenda")
    void agenda() throws Exception {
        UUID event = event(artist("Firma"), Instant.now().plus(Duration.ofDays(30)), 41.9, 2.8);
        JsonNode contract = create(PROMOTER);
        String url = url(contract);
        expect(send(put(url), FULL), 200);
        expect(send(put(url), "{\"linkedEventId\":\"" + event + "\",\"partyB\":{\"name\":\"Agencia Sur\"},\"feeAmount\":900}"), 200);
        expect(mine(post(url + "/send")), 200);
        expect(mine(post(url + "/sign")), 200);

        String title = "Contrato firmado: " + contract.get("referenceNumber").asText();
        for (int i = 0; i < 50 && agendaTasks(title).isEmpty(); i++) Thread.sleep(100);
        assertThat(agendaTasks(title)).singleElement().asString().contains("Agencia Sur").contains("900");
    }

    @Test
    @DisplayName("El listado va por páginas, trae solo lo propio y sus filtros se combinan")
    void listado() throws Exception {
        UUID owner = newPromoter();
        String signed = url(create(owner));
        expect(send(put(signed), FULL, owner), 200);
        expect(by(post(signed + "/send"), owner), 200);
        expect(by(post(signed + "/sign"), owner), 200);
        expect(send(post(CONTRACTS), "{\"type\":\"TICKETING\"}", owner), 201);

        assertThat(items(expect(by(get(CONTRACTS), owner), 200))).hasSize(2);
        assertThat(items(expect(by(get(CONTRACTS + "?status=SIGNED"), owner), 200)).findValuesAsText("partyBName")).containsExactly("Agencia Sur");
        assertThat(items(expect(by(get(CONTRACTS + "?type=TICKETING"), owner), 200)).findValuesAsText("type")).containsExactly("TICKETING");
        assertThat(items(expect(by(get(CONTRACTS + "?type=TICKETING&status=SIGNED"), owner), 200))).isEmpty();
        JsonNode page = expect(by(get(CONTRACTS + "?size=1"), owner), 200);
        assertThat(items(page).findValuesAsText("type")).containsExactly("TICKETING");
        assertThat(page.get("total").asInt()).isEqualTo(2);
        for (String bad : List.of("?size=0", "?page=-1", "?status=OTRO")) expect(by(get(CONTRACTS + bad), owner), 400);
    }

    @Test
    @DisplayName("Una cláusula propia se crea sin código y al borrarla deja de estar activa; las de sistema no se tocan")
    void clausulas() throws Exception {
        JsonNode created = expect(send(post(CLAUSES),
                "{\"category\":\"CUSTOM\",\"title\":\"Mía\",\"contentTemplate\":\"Texto\",\"applicableTypes\":[\"PERFORMANCE\"]}"), 201);
        assertThat(created.get("code").asText()).startsWith("CUSTOM-");
        assertThat(created.get("jurisdictionScope").asText()).isEqualTo("ANY");
        assertThat(created.get("version").asInt()).isEqualTo(1);

        JsonNode catalogue = items(expect(mine(get(CLAUSES + "?type=PERFORMANCE")), 200));
        assertThat(catalogue.findValuesAsText("code")).contains("SYS-PERFORMANCE-01", created.get("code").asText())
                .doesNotContain("SYS-TICKETING-01");
        assertThat(items(expect(mine(get(CLAUSES + "?type=TICKETING")), 200)).findValuesAsText("code"))
                .contains("SYS-TICKETING-01").doesNotContain(created.get("code").asText());
        String system = jdbc.queryForObject("SELECT id::text FROM clause_templates WHERE code = 'SYS-PERFORMANCE-01'", String.class);
        assertThat(problem(mine(delete(CLAUSES + "/" + system)), 403)).isEqualTo("SYSTEM_TEMPLATE_READ_ONLY");
        assertThat(problem(by(delete(CLAUSES + "/" + created.get("id").asText()), newPromoter()), 404)).isEqualTo("CLAUSE_TEMPLATE_NOT_FOUND");
        expect(mine(delete(CLAUSES + "/" + created.get("id").asText())), 204);
        assertThat(items(expect(mine(get(CLAUSES)), 200)).findValuesAsText("id")).doesNotContain(created.get("id").asText());
        assertThat(problem(mine(delete(CLAUSES + "/" + UUID.randomUUID())), 404)).isEqualTo("CLAUSE_TEMPLATE_NOT_FOUND");
    }

    @Test
    @DisplayName("Dos contratos creados a la vez reciben números distintos, y uno borrado no hace que se repita ninguno")
    void numeracion() throws Exception {
        UUID owner = newPromoter();
        List<Callable<String>> creations = Collections.nCopies(6, () -> create(owner).get("referenceNumber").asText());
        assertThat(Concurrently.run(creations)).doesNotHaveDuplicates().hasSize(6);

        jdbc.update("DELETE FROM contracts WHERE promoter_id = ? AND reference_number LIKE '%-002'", owner);
        assertThat(create(owner).get("referenceNumber").asText()).endsWith("-007");
    }

    @Test
    @DisplayName("El registro no se puede cambiar ni borrar ni desde la base de datos; solo desaparece con el contrato")
    void registroDeSoloInsercion() throws Exception {
        UUID id = UUID.fromString(create(PROMOTER).get("id").asText());
        assertThatThrownBy(() -> jdbc.update("UPDATE contract_audit_trail SET actor = 'otro' WHERE contract_id = ?", id))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update("DELETE FROM contract_audit_trail WHERE contract_id = ?", id))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.execute("TRUNCATE contract_audit_trail")).isInstanceOf(DataIntegrityViolationException.class);
        assertThat(jdbc.update("DELETE FROM contracts WHERE id = ?", id)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM contract_audit_trail WHERE contract_id = ?", Integer.class, id)).isZero();
    }

    @Test
    @DisplayName("Una petición que parte de datos ya cambiados recibe un conflicto y no pisa nada")
    void bloqueoOptimista() throws Exception {
        String url = url(create(PROMOTER));
        List<Callable<Integer>> edits = IntStream.range(0, 8).<Callable<Integer>>mapToObj(i -> () ->
                mvc.perform(send(put(url), FULL.replace("Agencia Sur", "Agencia " + i))).andReturn().getResponse().getStatus()).toList();
        assertThat(Concurrently.run(edits)).contains(200).allMatch(status -> status == 200 || status == 409);
        assertThat(expect(mine(get(url)), 200).at("/partyB/name").asText()).startsWith("Agencia ");
    }

    @Test
    @DisplayName("El contrato hecho con las cláusulas de su tipo lleva la marca, el evento y su producción, y queda en el registro")
    void desdePlantilla() throws Exception {
        UUID event = event(artist("Plantilla"), Instant.now().plus(Duration.ofDays(30)), 41.9, 2.8);
        JsonNode created = expect(send(post(CONTRACTS + "/from-template"),
                "{\"type\":\"PERFORMANCE\",\"partyAName\":\"P\",\"linkedEventId\":\"" + event + "\"}"), 201);
        assertThat(created.get("clauses").size()).isGreaterThan(3);
        assertThat(created.get("linkedEventId").asText()).isEqualTo(event.toString());
        assertThat(created.get("linkStatus").asText()).isEqualTo("LINKED");
        assertThat(created.at("/layout/accentColor").asText()).startsWith("#");
        assertThat(actions(url(created))).containsExactly("CREATED");
        assertThat(problem(send(post(CONTRACTS + "/from-template"),
                "{\"type\":\"PERFORMANCE\",\"linkedEventId\":\"" + UUID.randomUUID() + "\"}"), 422)).isEqualTo("CONTRACT_EVENT_NOT_OWNED");
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private JsonNode create(UUID owner) throws Exception {
        return expect(send(post(CONTRACTS), "{\"type\":\"PERFORMANCE\"}", owner), 201);
    }

    private static String url(JsonNode contract) {
        return CONTRACTS + "/" + contract.get("id").asText();
    }

    /** El registro del contrato, lo último primero. */
    private List<String> actions(String url) throws Exception {
        return items(expect(mine(get(url + "/audit-trail")), 200)).findValuesAsText("action");
    }

    private List<String> agendaTasks(String title) {
        return jdbc.queryForList("SELECT description FROM agenda_entries WHERE promoter_id = ? AND title = ?", String.class, PROMOTER, title);
    }

    private static JsonNode items(JsonNode list) {
        return list.get("content");
    }

    private String problem(MockHttpServletRequestBuilder request, int status) throws Exception {
        return expect(request, status).get("code").asText();
    }

    private static MockHttpServletRequestBuilder mine(MockHttpServletRequestBuilder request) {
        return by(request, PROMOTER);
    }

    private static MockHttpServletRequestBuilder by(MockHttpServletRequestBuilder request, UUID owner) {
        return request.with(promoter(owner));
    }

    private static MockHttpServletRequestBuilder send(MockHttpServletRequestBuilder request, String body) {
        return send(request, body, PROMOTER);
    }

    private static MockHttpServletRequestBuilder send(MockHttpServletRequestBuilder request, String body, UUID owner) {
        return by(request, owner).contentType(MediaType.APPLICATION_JSON).content(body);
    }
}
