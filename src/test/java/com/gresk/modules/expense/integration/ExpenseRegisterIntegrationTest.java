package com.gresk.modules.expense.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.modules.email.domain.port.out.EmailSenderPort;
import com.gresk.shared.domain.port.out.FileStoragePort;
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
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

/** Registro de gastos, pagos, anticipos de artistas y cierre de una producción. */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
class ExpenseRegisterIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    private static final UUID OWNER = UUID.fromString("11111111-1111-1111-1111-111111111101");
    private static final UUID OTHER = UUID.fromString("11111111-1111-1111-1111-111111111102");
    private static final String IBAN = "ES91 2100 0418 4502 0005 1332";

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private JdbcTemplate jdbc;
    @MockitoBean private EmailSenderPort emailSender;
    @MockitoBean private FileStoragePort storage;

    private UUID event;
    private UUID show;
    private String base;

    @BeforeEach
    void setUp() {
        event = UUID.randomUUID();
        show = UUID.randomUUID();
        base = "/api/v1/shows/" + show;
        jdbc.update("""
                INSERT INTO events (id, title, promoter_id, status, event_date, amount, currency)
                VALUES (?, 'Bolo', ?, 'PUBLISHED', now(), 20, 'EUR')""", event, OWNER);
        jdbc.update("""
                INSERT INTO shows (id, promoter_id, name, status, linked_marketplace_event_id, created_at, updated_at)
                VALUES (?, ?, 'Bolo', 'FINALIZADO', ?, now(), now())""", show, OWNER, event);
    }

    @Test
    @DisplayName("Un gasto pasa por sin factura, por revisar, aprobado y pagado, con IVA y retención")
    void expenseLifecycle() throws Exception {
        String id = create("{\"category\":\"VENUE_RENTAL\",\"beneficiary\":\"Sala Uno\",\"budgetAmount\":1000}");
        assertThat(row(id).get("status").asText()).isEqualTo("MISSING");

        String invoice = "{\"category\":\"VENUE_RENTAL\",\"beneficiary\":\"Sala Uno\",\"budgetAmount\":1000,"
                + "\"actualAmount\":1200,\"vatRate\":21,\"withholdingRate\":19%s}";
        send(put(base + "/expenses/" + id), OWNER, invoice.formatted(""), 200);
        assertThat(row(id).get("status").asText()).isEqualTo("REVIEW");
        money(row(id), "total", "1224.00");      // 1200 + 252 − 228
        money(row(id), "pending", "1224.00");

        pay(id, "Transferencia", 422);           // sin aprobar
        send(post(base + "/expenses/" + id + "/approve"), OWNER, null, 200);
        assertThat(pay(id, "Transferencia", 422)).contains("IBAN");

        send(put(base + "/expenses/" + id), OWNER, invoice.formatted(",\"iban\":\"ES91 2100 0418 4502 0005 1333\""), 400);
        send(put(base + "/expenses/" + id), OWNER, invoice.formatted(",\"iban\":\"" + IBAN + "\""), 200);
        assertThat(row(id).get("status").asText()).isEqualTo("APPROVED");   // el IBAN no obliga a revisar otra vez

        pay(id, "Transferencia", 200);
        assertThat(row(id).get("status").asText()).isEqualTo("PAID");
        money(row(id), "paid", "1224.00");
        pay(id, "Transferencia", 422);           // dos veces, no

        // El IBAN se recuerda para el siguiente gasto del mismo proveedor
        String second = create("{\"category\":\"OTHER\",\"beneficiary\":\"sala uno\",\"actualAmount\":50}");
        assertThat(row(second).get("iban").asText()).isEqualTo("ES9121000418450200051332");

        send(delete(base + "/expenses/" + id), OWNER, null, 422);
        send(post(base + "/expenses/" + id + "/reopen"), OWNER, null, 200);
        assertThat(row(id).get("status").asText()).isEqualTo("APPROVED");
        send(delete(base + "/expenses/" + id), OWNER, null, 200);
    }

    @Test
    @DisplayName("Si uno no se puede pagar, no se paga ninguno")
    void payIsAllOrNothing() throws Exception {
        String ok = create("{\"category\":\"OTHER\",\"beneficiary\":\"A\",\"actualAmount\":10}");
        send(post(base + "/expenses/" + ok + "/approve"), OWNER, null, 200);
        String missing = create("{\"category\":\"OTHER\",\"beneficiary\":\"B\",\"budgetAmount\":10}");
        send(post(base + "/expenses/pay"), OWNER,
                "{\"ids\":[\"" + ok + "\",\"" + missing + "\"],\"method\":\"Efectivo\"}", 422);
        assertThat(row(ok).get("status").asText()).isEqualTo("APPROVED");
        pay(ok, "Efectivo", 200);                // en efectivo no hace falta IBAN
    }

    @Test
    @DisplayName("Otra promotora no ve ni toca los gastos")
    void ownership() throws Exception {
        String id = create("{\"category\":\"OTHER\",\"beneficiary\":\"A\",\"actualAmount\":10}");
        send(get(base + "/expenses"), OTHER, null, 404);
        send(post(base + "/expenses/" + id + "/approve"), OTHER, null, 404);
        send(delete(base + "/expenses/" + id), OTHER, null, 404);
        send(post(base + "/close"), OTHER, "{\"attendance\":1,\"revenue\":1}", 404);
        assertThat(send(get("/api/v1/expenses/summary"), OTHER, null, 200)).doesNotContain(show.toString());
    }

    @Test
    @DisplayName("El anticipo ya pagado se descuenta del saldo al aprobar la liquidación")
    void depositIsDeductedFromBalance() throws Exception {
        UUID contract = contract("SIGNED", 3000);
        String deposit = deposit(contract, 1500);
        deposit(contract, 1500);                 // segundo plazo: lo sustituye el saldo
        send(post("/api/v1/finance/installments/" + deposit + "/pay"), OWNER,
                "{\"paidDate\":\"2026-01-10\",\"paymentMethod\":\"Transferencia\",\"withholdingKind\":\"NONE\"}", 200);
        money(row(contract.toString()), "pending", "1500.00");

        String settlement = settlement(contract, 3000);
        assertThat(row(contract.toString()).get("status").asText()).isEqualTo("REVIEW");
        send(post("/api/v1/finance/settlements/" + settlement + "/approve"), OWNER, null, 200);

        JsonNode plan = json(get("/api/v1/finance/installments/contracts/" + contract));
        assertThat(pendingAmounts(plan)).containsExactly(new BigDecimal("1500.00"));   // antes: 3000 además del anticipo

        JsonNode artist = row(contract.toString());
        assertThat(artist.get("status").asText()).isEqualTo("APPROVED");
        money(artist, "paid", "1500.00");
        money(artist, "pending", "1500.00");

        pay(contract.toString(), "Efectivo", 200);
        assertThat(row(contract.toString()).get("status").asText()).isEqualTo("PAID");
        money(row(contract.toString()), "paid", "3000.00");
        assertThat(settlementStatus(settlement)).isEqualTo("PAID");
    }

    @Test
    @DisplayName("Si el anticipo ya lo cubre todo, la liquidación queda pagada y sin saldo")
    void nothingLeftToPay() throws Exception {
        UUID contract = contract("SIGNED", 1000);
        pay(contract.toString(), "Efectivo", 200);      // sin plazos creados: se anota el caché entero
        String settlement = settlement(contract, 1000);
        send(post("/api/v1/finance/settlements/" + settlement + "/approve"), OWNER, null, 200);
        assertThat(settlementStatus(settlement)).isEqualTo("PAID");
        assertThat(pendingAmounts(json(get("/api/v1/finance/installments/contracts/" + contract)))).isEmpty();
    }

    @Test
    @DisplayName("Anular una liquidación quita su saldo y permite calcular otra")
    void voidCancelsBalance() throws Exception {
        UUID contract = contract("SIGNED", 800);
        String settlement = settlement(contract, 800);
        send(post("/api/v1/finance/settlements/" + settlement + "/approve"), OWNER, null, 200);
        send(post("/api/v1/finance/settlements/" + settlement + "/void"), OWNER, null, 204);
        assertThat(pendingAmounts(json(get("/api/v1/finance/installments/contracts/" + contract)))).isEmpty();
        money(row(contract.toString()), "pending", "800.00");

        String agreement = jdbc.queryForObject("SELECT settlement_agreement_id::text FROM settlements WHERE id = ?::uuid",
                String.class, settlement);
        String again = objectMapper.readTree(send(post("/api/v1/finance/settlements/agreements/" + agreement + "/calculate"),
                OWNER, null, 200)).get("id").asText();
        assertThat(again).isNotEqualTo(settlement);
    }

    @Test
    @DisplayName("IVA y retención del artista se guardan sin tocar su caché")
    void artistTaxes() throws Exception {
        UUID contract = contract("SIGNED", 1000);
        send(put(base + "/expenses/" + contract), OWNER,
                "{\"vatRate\":10,\"withholdingRate\":15,\"actualAmount\":1,\"iban\":\"" + IBAN + "\"}", 200);
        JsonNode artist = row(contract.toString());
        money(artist, "actual", "1000.00");
        money(artist, "pending", "950.00");
        pay(contract.toString(), "Transferencia", 200);
        money(row(contract.toString()), "paid", "950.00");
        assertThat(row(contract.toString()).get("status").asText()).isEqualTo("PAID");
    }

    @Test
    @DisplayName("No se cierra con facturas sin llegar o sin revisar; sí con pagos pendientes")
    void closing() throws Exception {
        contract("SIGNED", 500);
        UUID unsigned = contract("SENT", 300);
        String sala = create("{\"category\":\"VENUE_RENTAL\",\"beneficiary\":\"Sala Uno\",\"budgetAmount\":1000}");
        String body = "{\"attendance\":120,\"revenue\":2400}";

        assertThat(send(post(base + "/close"), OWNER, body, 422)).contains("Sala Uno", "firmar el contrato");
        jdbc.update("UPDATE contracts SET status = 'CANCELLED' WHERE id = ?", unsigned);
        send(put(base + "/expenses/" + sala), OWNER,
                "{\"category\":\"VENUE_RENTAL\",\"beneficiary\":\"Sala Uno\",\"budgetAmount\":1000,\"actualAmount\":900,\"vatRate\":21}", 200);
        assertThat(send(post(base + "/close"), OWNER, body, 422)).contains("revisar");
        send(post(base + "/expenses/" + sala + "/approve"), OWNER, null, 200);

        JsonNode closed = objectMapper.readTree(send(post(base + "/close"), OWNER, body, 200));
        assertThat(closed.at("/production/status").asText()).isEqualTo("LIQUIDADO");
        money(closed.at("/production/closing"), "costs", "1400");     // sin IVA
        money(closed.at("/production/closing"), "net", "1000");

        // Cerrada: los importes no se tocan, los pagos sí
        send(post(base + "/expenses"), OWNER, "{\"category\":\"OTHER\",\"beneficiary\":\"X\",\"actualAmount\":1}", 422);
        send(post(base + "/expenses/" + sala + "/reopen"), OWNER, null, 422);
        pay(sala, "Efectivo", 200);
        send(post(base + "/close"), OWNER, body, 422);
    }

    @Test
    @DisplayName("En una producción cerrada antes del registro se puede completar una factura que faltaba, una vez")
    void lateInvoiceOnClosedProduction() throws Exception {
        String id = create("{\"category\":\"SGAE_ROYALTIES\",\"beneficiary\":\"SGAE\",\"budgetAmount\":100}");
        jdbc.update("""
                UPDATE shows SET status = 'LIQUIDADO', settlement_actual_attendance = 1, settlement_actual_revenue = 1,
                       settlement_actual_costs = 1, settlement_net_result = 0, settlement_settled_at = now() WHERE id = ?""", show);
        String invoice = "{\"category\":\"SGAE_ROYALTIES\",\"beneficiary\":\"SGAE\",\"budgetAmount\":100,\"actualAmount\":%d}";
        send(put(base + "/expenses/" + id), OWNER, invoice.formatted(90), 200);
        send(post(base + "/expenses/" + id + "/approve"), OWNER, null, 200);
        send(put(base + "/expenses/" + id), OWNER, invoice.formatted(95), 422);
    }

    @Test
    @DisplayName("El resultado del evento usa la factura real y, si no ha llegado, lo previsto")
    void pnlUsesRegister() throws Exception {
        contract("SIGNED", 500);
        create("{\"category\":\"OTHER\",\"beneficiary\":\"A\",\"budgetAmount\":100,\"actualAmount\":150}");
        create("{\"category\":\"OTHER\",\"beneficiary\":\"B\",\"budgetAmount\":70}");
        JsonNode pnl = json(get("/api/v1/finance/events/" + event + "/pnl"));
        money(pnl, "totalFixedCosts", "720");
    }

    @Test
    @DisplayName("Los costes del simulador se copian una sola vez")
    void importSimulator() throws Exception {
        jdbc.update("""
                UPDATE shows SET confirmed_capacity = 200, expected_sellout_percent = 50, cost_line_items =
                '[{"category":"STAFF","label":"Personal","amount":300,"nature":"FIXED"},
                  {"category":"OTHER","label":"Pulseras","amount":2,"nature":"VARIABLE_PER_ATTENDEE"}]'::jsonb WHERE id = ?""", show);
        JsonNode r = objectMapper.readTree(send(post(base + "/expenses/import-simulator"), OWNER, null, 200));
        money(r.get("totals"), "budget", "500.00");
        send(post(base + "/expenses/import-simulator"), OWNER, null, 422);
    }

    // ── ayudas ───────────────────────────────────────────────────────────────

    private String create(String body) throws Exception {
        return objectMapper.readTree(send(post(base + "/expenses"), OWNER, body, 201)).get("id").asText();
    }

    private String pay(String id, String method, int expected) throws Exception {
        return send(post(base + "/expenses/pay"), OWNER, "{\"ids\":[\"" + id + "\"],\"method\":\"" + method + "\"}", expected);
    }

    private JsonNode row(String id) throws Exception {
        for (JsonNode e : json(get(base + "/expenses")).get("expenses")) {
            if (e.get("id").asText().equals(id)) return e;
        }
        throw new AssertionError("No está el gasto " + id);
    }

    private static void money(JsonNode node, String field, String expected) {
        assertThat(node.get(field).decimalValue()).as(field).isEqualByComparingTo(expected);
    }

    private UUID contract(String status, int fee) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO contracts (id, promoter_id, type, status, reference_number, party_b_name, fee_amount, fee_currency,
                                       linked_event_id, show_id, created_at, updated_at)
                VALUES (?, ?, 'PERFORMANCE', ?, ?, 'Banda', ?, 'EUR', ?, ?, now(), now())""",
                id, OWNER, status, "T-" + id.toString().substring(0, 8), fee, event, show);
        return id;
    }

    private String deposit(UUID contract, int amount) throws Exception {
        return objectMapper.readTree(send(post("/api/v1/finance/installments/deposits"), OWNER,
                "{\"linkedContractId\":\"" + contract + "\",\"amount\":" + amount
                        + ",\"currency\":\"EUR\",\"dueDate\":\"2026-01-10\",\"description\":\"Plazo\"}", 201)).get("id").asText();
    }

    private String settlement(UUID contract, int guaranteed) throws Exception {
        String agreement = objectMapper.readTree(send(post("/api/v1/finance/settlements/agreements"), OWNER,
                "{\"linkedContractId\":\"" + contract + "\",\"dealType\":\"FLAT_FEE\",\"guaranteedAmount\":" + guaranteed + "}", 201))
                .get("id").asText();
        return objectMapper.readTree(send(post("/api/v1/finance/settlements/agreements/" + agreement + "/calculate"),
                OWNER, null, 200)).get("id").asText();
    }

    private String settlementStatus(String id) throws Exception {
        return json(get("/api/v1/finance/settlements/" + id)).get("status").asText();
    }

    private static List<BigDecimal> pendingAmounts(JsonNode plan) {
        return java.util.stream.StreamSupport.stream(plan.spliterator(), false)
                .filter(i -> List.of("PENDING", "OVERDUE").contains(i.get("status").asText()))
                .map(i -> i.get("amount").decimalValue().setScale(2)).toList();
    }

    private JsonNode json(MockHttpServletRequestBuilder request) throws Exception {
        return objectMapper.readTree(send(request, OWNER, null, 200));
    }

    private String send(MockHttpServletRequestBuilder request, UUID promoter, String body, int expected) throws Exception {
        request.with(authentication(new UsernamePasswordAuthenticationToken(
                promoter.toString(), null, List.of(new SimpleGrantedAuthority("ROLE_PROMOTER")))));
        if (body != null) request.contentType("application/json").content(body);
        var response = mvc.perform(request).andReturn().getResponse();
        String text = response.getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        assertThat(response.getStatus()).as(text).isEqualTo(expected);
        return text;
    }
}
