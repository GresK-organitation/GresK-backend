package com.gresk.modules.finance.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.gresk.support.CommunityIntegrationTest;
import com.gresk.support.Concurrently;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/** El dinero de un concierto de principio a fin, por HTTP y contra PostgreSQL. */
class FinanceLifecycleIT extends CommunityIntegrationTest {

    private static final String BASE = "/api/v1/finance";

    private static final String LINE = "{\"description\":\"Patrocinio\",\"quantity\":1,\"unitPriceAmount\":100,\"taxRatePercentage\":21}";
    private static final LocalDate TODAY = LocalDate.now(ZoneId.of("Europe/Madrid"));

    private UUID event;

    @BeforeEach
    void setUp() {
        event = event(artist("Banda"), Instant.now().plus(30, ChronoUnit.DAYS), 41.98, 2.82);
        jdbc.update("""
                INSERT INTO promoter_company_profiles (promoter_id, name, tax_id, address, country) VALUES (?, 'Promotora SL', 'B00000000', 'Calle 2, Girona', 'ES')
                ON CONFLICT DO NOTHING""", PROMOTER);
    }

    @Test
    void budgetAndProfitAndLossAddUp() throws Exception {
        sell(10, "22.00");
        String plan = send(post(BASE + "/events/" + event + "/plan"), "{\"deviationThresholdPercentage\":5}", 201).get("id").asText();
        send(post(BASE + "/events/" + event + "/plan"), "{}", 409);
        String line = send(post(BASE + "/plans/" + plan + "/cost-lines"), """
                {"category":"FIXED","subcategory":"VENUE_RENTAL","description":"Sala","budgetedAmount":80.50}""", 201).get("id").asText();
        send(post(BASE + "/plans/" + plan + "/cost-lines"), """
                {"category":"VARIABLE","subcategory":"SGAE_ROYALTIES","description":"SGAE","variablePercentage":8.5}""", 201);

        JsonNode pnl = send(get(BASE + "/events/" + event + "/pnl"), null, 200);
        amount(pnl, "grossRevenue", "220.00");
        amount(pnl, "ticketVatRate", "10.00");
        amount(pnl, "netRevenue", "200.00");
        amount(pnl, "totalFixedCosts", "80.50");
        amount(pnl, "totalVariableCosts", "17.00");
        amount(pnl, "netProfit", "102.50");
        amount(pnl.get("costBreakdown"), "SGAE_ROYALTIES", "17.00");
        assertThat(pnl.get("ticketsSold").asInt()).isEqualTo(10);

        send(put(BASE + "/plans/" + plan + "/cost-lines/" + line), """
                {"category":"FIXED","subcategory":"VENUE_RENTAL","description":"Sala","budgetedAmount":300}""", 200);
        amount(send(get(BASE + "/events/" + event + "/pnl"), null, 200), "netProfit", "-117.00");
        JsonNode lines = send(get(BASE + "/events/" + event + "/plan"), null, 200).get("costLines");
        assertThat(lines).hasSize(2);
        assertThat(lines.get(0).get("id").asText()).isEqualTo(line);
        send(delete(BASE + "/plans/" + plan + "/cost-lines/" + line), null, 204);
        amount(send(get(BASE + "/events/" + event + "/pnl"), null, 200), "netProfit", "183.00");
    }

    @Test
    void invoiceIsIssuedWithItsTaxesAndPaid() throws Exception {
        JsonNode invoice = send(post(BASE + "/invoices"), invoice("""
                {"description":"Patrocinio","quantity":3,"unitPriceAmount":33.33,"taxRatePercentage":21},
                {"description":"Catering","quantity":1,"unitPriceAmount":10.05,"taxRatePercentage":10}"""), 201);
        amount(invoice, "subtotal", "110.04");
        amount(invoice, "taxAmount", "22.00");
        amount(invoice, "total", "132.04");
        assertThat(invoice.get("status").asText()).isEqualTo("ISSUED");
        String id = invoice.get("id").asText();
        assertThat(send(post(BASE + "/invoices/" + id + "/mark-paid"), null, 200).get("status").asText()).isEqualTo("PAID");
        send(post(BASE + "/invoices/" + id + "/mark-paid"), null, 422);
    }

    @Test
    void installmentIsPaidWithItsWithholding() throws Exception {
        UUID contract = contract();
        String id = send(post(BASE + "/installments/deposits"), deposit(contract, "100.10"), 201).get("id").asText();
        JsonNode paid = send(post(BASE + "/installments/" + id + "/pay"), """
                {"paidDate":"%s","paymentMethod":"Transferencia","withholdingKind":"IRPF_DOMESTIC"}""".formatted(TODAY), 200);
        assertThat(paid.get("status").asText()).isEqualTo("PAID");
        amount(paid.get("withholding"), "ratePercentage", "15.00");
        amount(paid.get("withholding"), "withheldAmount", "15.02");
        send(post(BASE + "/installments/" + id + "/cancel"), null, 422);

        JsonNode preview = send(post(BASE + "/installments/withholding/calculate"),
                "{\"taxBaseAmount\":1000,\"withholdingKind\":\"IRNR_NON_RESIDENT\"}", 200);
        amount(preview, "withheldAmount", "240.00");
    }

    @Test
    void settlementPaysTheBetterOfGuaranteeAndPercentageAndClosesWithItsBalance() throws Exception {
        sell(50, "22.00");
        UUID contract = contract();
        String deposit = send(post(BASE + "/installments/deposits"), deposit(contract, "200"), 201).get("id").asText();
        pay(deposit);
        String agreement = send(post(BASE + "/settlements/agreements"), "{\"linkedContractId\":\"" + contract
                + "\",\"dealType\":\"VERSUS\",\"guaranteedAmount\":500,\"artistPercentage\":70}", 201).get("id").asText();
        send(post(BASE + "/settlements/agreements"), "{\"linkedContractId\":\"" + contract
                + "\",\"dealType\":\"FLAT_FEE\",\"guaranteedAmount\":500}", 409);

        assertThat(send(post(BASE + "/settlements/agreements/" + agreement + "/calculate"), null, 422).get("code").asText())
                .isEqualTo("TICKETING_COMMISSION_MISSING");
        JsonNode settlement = send(post(BASE + "/settlements/agreements/" + agreement + "/calculate"), "{\"ticketingCommission\":0}", 200);
        amount(settlement, "grossBoxOffice", "1100.00");
        amount(settlement, "vatDeducted", "100.00");
        amount(settlement, "netBoxOffice", "1000.00");
        amount(settlement, "percentageComponent", "700.00");
        amount(settlement, "artistPayableAmount", "700.00");
        String id = settlement.get("id").asText();
        assertThat(send(post(BASE + "/settlements/" + id + "/approve"), null, 422).get("code").asText()).isEqualTo("SETTLEMENT_BEFORE_EVENT");
        concertIsOver();
        sell(1, "22.00");
        assertThat(send(post(BASE + "/settlements/" + id + "/approve"), null, 409).get("code").asText()).isEqualTo("SETTLEMENT_OUTDATED");
        jdbc.update("DELETE FROM tickets WHERE id = (SELECT id FROM tickets WHERE event_id = ? LIMIT 1)", event);
        assertThat(send(post(BASE + "/settlements/" + id + "/approve"), null, 200).get("status").asText()).isEqualTo("APPROVED");
        send(delete(BASE + "/settlements/agreements/" + agreement), null, 422);

        assertThat(jdbc.queryForObject("SELECT amount FROM payment_installments WHERE linked_settlement_id = ?::uuid", BigDecimal.class, id))
                .isEqualByComparingTo("500.00");
        pay(jdbc.queryForObject("SELECT id::text FROM payment_installments WHERE linked_settlement_id = ?::uuid", String.class, id));
        assertThat(send(get(BASE + "/settlements/" + id), null, 200).get("status").asText()).isEqualTo("PAID");
        send(post(BASE + "/settlements/" + id + "/void"), null, 422);
    }

    @Test
    void aWrongSettlementIsReplacedAndItsInstallmentsComeBack() throws Exception {
        sell(50, "22.00");
        concertIsOver();
        UUID contract = contract();
        String deposit = send(post(BASE + "/installments/deposits"), deposit(contract, "500"), 201).get("id").asText();
        String agreement = send(post(BASE + "/settlements/agreements"), "{\"linkedContractId\":\"" + contract
                + "\",\"dealType\":\"FLAT_FEE\",\"guaranteedAmount\":5000}", 201).get("id").asText();
        String wrong = send(post(BASE + "/settlements/agreements/" + agreement + "/calculate"), null, 200).get("id").asText();
        send(post(BASE + "/settlements/" + wrong + "/approve"), null, 200);
        assertThat(installmentStatus(deposit)).isEqualTo("CANCELLED");

        // Si los datos nuevos no valen, todo se queda como estaba.
        send(post(BASE + "/settlements/" + wrong + "/correct"), "{\"dealType\":\"DOOR_SPLIT\",\"artistPercentage\":70}", 422);
        assertThat(send(get(BASE + "/settlements/" + wrong), null, 200).get("status").asText()).isEqualTo("APPROVED");

        JsonNode corrected = send(post(BASE + "/settlements/" + wrong + "/correct"),
                "{\"dealType\":\"DOOR_SPLIT\",\"artistPercentage\":70,\"percentageBase\":\"BOX_OFFICE_WITHOUT_VAT\"}", 201);
        amount(corrected, "artistPayableAmount", "700.00");
        assertThat(corrected.get("agreementActive").asBoolean()).isTrue();
        JsonNode old = send(get(BASE + "/settlements/" + wrong), null, 200);
        assertThat(old.get("status").asText()).isEqualTo("VOIDED");
        assertThat(old.get("agreementActive").asBoolean()).isFalse();
        assertThat(installmentStatus(deposit)).isEqualTo("PENDING");
    }

    @Test
    void supplierInvoiceIsComparedWithItsBudgetAndPaidOnceValidated() throws Exception {
        String plan = send(post(BASE + "/events/" + event + "/plan"), "{}", 201).get("id").asText();
        String line = send(post(BASE + "/plans/" + plan + "/cost-lines"), """
                {"category":"FIXED","subcategory":"PRODUCTION","description":"Sonido","budgetedAmount":100}""", 201).get("id").asText();
        String number = "A-" + UUID.randomUUID(); // la base de datos se comparte y el número no se puede repetir
        String body = "{\"linkedEventId\":\"" + event + "\",\"linkedCostLineId\":\"" + line + "\","
                + "\"supplierName\":\"Sonido SL\",\"supplierInvoiceNumber\":\"" + number + "\",\"amount\":150,\"taxAmount\":31.50,"
                + "\"issueDate\":\"" + TODAY + "\",\"dueDate\":\"" + TODAY.plusDays(30) + "\"}";
        JsonNode invoice = send(post(BASE + "/supplier-invoices"), body, 201);
        assertThat(send(post(BASE + "/supplier-invoices"), body.replace("Sonido SL", "SONIDO SL "), 409).get("code").asText())
                .isEqualTo("DUPLICATE_SUPPLIER_INVOICE");
        amount(invoice, "total", "181.50");
        amount(invoice, "deviationPercentage", "50.00");
        assertThat(invoice.get("deviationExceedsThreshold").asBoolean()).isTrue();
        String id = invoice.get("id").asText();
        send(post(BASE + "/supplier-invoices/" + id + "/mark-paid"), null, 422);
        assertThat(send(post(BASE + "/supplier-invoices/" + id + "/validate"), null, 200).get("status").asText()).isEqualTo("VALIDATED");
        assertThat(send(post(BASE + "/supplier-invoices/" + id + "/mark-paid"), null, 200).get("status").asText()).isEqualTo("PAID");
        send(post(BASE + "/supplier-invoices/" + id + "/dispute"), "{\"reason\":\"No\"}", 422);

        // El presupuesto se puede seguir tocando, pero no quitar un coste que tiene facturas.
        send(post(BASE + "/plans/" + plan + "/cost-lines"), """
                {"category":"FIXED","subcategory":"OTHER","description":"Taxi","budgetedAmount":20}""", 201);
        assertThat(send(delete(BASE + "/plans/" + plan + "/cost-lines/" + line), null, 409).get("code").asText()).isEqualTo("COST_LINE_IN_USE");
        assertThat(send(get(BASE + "/supplier-invoices/events/" + event), null, 200).get("total").asInt()).isEqualTo(1);
    }

    @Test
    void rectifyingLeavesTheInvoiceUntouchedAndAtZero() throws Exception {
        JsonNode invoice = send(post(BASE + "/invoices"), invoice(LINE), 201);
        String url = BASE + "/invoices/" + invoice.get("id").asText();
        JsonNode rectifying = send(post(url + "/rectify"), "{\"reason\":\"Patrocinio cancelado\"}", 201);
        assertThat(rectifying.get("invoiceNumber").asText()).startsWith("RECT-" + TODAY.getYear() + "-");
        amount(rectifying, "total", "-121.00");
        send(post(BASE + "/events/" + event + "/plan"), "{}", 201);
        amount(send(get(BASE + "/events/" + event + "/pnl"), null, 200), "invoicedIncome", "0");
        send(post(BASE + "/invoices"), invoice(LINE), 201);
        amount(send(get(BASE + "/events/" + event + "/pnl"), null, 200), "invoicedIncome", "100.00");
        assertThat(rectifying.get("rectification").get("invoiceNumber").asText()).isEqualTo(invoice.get("invoiceNumber").asText());
        assertThat(send(post(url + "/rectify"), "{\"reason\":\"Otra vez\"}", 409).get("code").asText()).isEqualTo("INVOICE_ALREADY_RECTIFIED");

        JsonNode saved = send(get(BASE + "/invoices/events/" + event), null, 200).get("content");
        assertThat(saved).hasSize(3);
        JsonNode original = StreamSupport.stream(saved.spliterator(), false).filter(row -> row.get("id").equals(invoice.get("id"))).findFirst().orElseThrow();
        assertThat(original.get("status").asText()).isEqualTo("CANCELLED");
        ((ObjectNode) original).remove("status");
        ((ObjectNode) invoice).remove("status");
        assertThat(original.toString()).isEqualTo(invoice.toString());
    }

    @Test
    void theDatabaseItselfRejectsChangingAnIssuedInvoice() throws Exception {
        UUID id = UUID.fromString(send(post(BASE + "/invoices"), invoice(LINE), 201).get("id").asText());
        assertThatThrownBy(() -> jdbc.update("UPDATE invoices SET total = 1 WHERE id = ?", id)).hasMessageContaining("no se puede modificar");
        assertThatThrownBy(() -> jdbc.update("UPDATE invoices SET recipient_name = 'Otra' WHERE id = ?", id)).hasMessageContaining("no se puede modificar");
    }

    @Test
    void invoicesIssuedAtTheSameTimeGetConsecutiveNumbers() throws Exception {
        Callable<Integer> issue = () -> sequence(send(post(BASE + "/invoices"), invoice(LINE), 201));
        List<Integer> numbers = Concurrently.run(Collections.nCopies(8, issue)).stream().sorted().toList();
        assertThat(numbers).isEqualTo(IntStream.range(numbers.get(0), numbers.get(0) + 8).boxed().toList());
    }

    @Test
    void anInvoiceThatFailsDoesNotUseUpItsNumber() throws Exception {
        int first = sequence(send(post(BASE + "/invoices"), invoice(LINE), 201));
        send(post(BASE + "/invoices"), invoice("{\"description\":\"X\",\"quantity\":2,\"unitPriceAmount\":9999999999,\"taxRatePercentage\":21}"), 400);
        assertThat(sequence(send(post(BASE + "/invoices"), invoice(LINE), 201))).isEqualTo(first + 1);
    }

    @Test
    void anInvoiceIsOnlyRectifiedOnceEvenIfAskedTwiceAtTheSameTime() throws Exception {
        String url = BASE + "/invoices/" + send(post(BASE + "/invoices"), invoice(LINE), 201).get("id").asText();
        send(post(url + "/mark-paid"), null, 200);
        List<Integer> statuses = Concurrently.run(Stream.generate(() -> statusOf(post(url + "/rectify").with(promoter(PROMOTER))
                .contentType("application/json").content("{\"reason\":\"Devolución\"}"))).limit(2).toList());
        assertThat(statuses).containsExactlyInAnyOrder(201, 409);
    }

    @Test
    void withoutCompanyDetailsNothingIsIssued() throws Exception {
        jdbc.update("DELETE FROM promoter_company_profiles WHERE promoter_id = ?", PROMOTER);
        assertThat(send(post(BASE + "/invoices"), invoice(LINE), 422).get("code").asText()).isEqualTo("INVOICE_ISSUER_INCOMPLETE");
    }

    @Test
    void theLastTwoInstallmentsPaidAtTheSameTimeCloseTheSettlement() throws Exception {
        UUID contract = contract();
        String agreement = send(post(BASE + "/settlements/agreements"), "{\"linkedContractId\":\"" + contract
                + "\",\"dealType\":\"FLAT_FEE\",\"guaranteedAmount\":500}", 201).get("id").asText();
        String settlement = send(post(BASE + "/settlements/agreements/" + agreement + "/calculate"), null, 200).get("id").asText();
        concertIsOver();
        send(post(BASE + "/settlements/" + settlement + "/approve"), null, 200);
        String balance = jdbc.queryForObject("SELECT id::text FROM payment_installments WHERE linked_settlement_id = ?::uuid", String.class, settlement);
        jdbc.update("UPDATE payment_installments SET amount = 300 WHERE id = ?::uuid", balance);
        String rest = send(post(BASE + "/installments/deposits"), deposit(contract, "200"), 201).get("id").asText();
        Concurrently.run(List.of(balance, rest).stream().<Callable<Boolean>>map(id -> () -> {
            pay(id);
            return true;
        }).toList());
        assertThat(send(get(BASE + "/settlements/" + settlement), null, 200).get("status").asText()).isEqualTo("PAID");
    }

    @Test
    void whatBelongsToAnotherPromoterDoesNotExist() throws Exception {
        String plan = send(post(BASE + "/events/" + event + "/plan"), "{}", 201).get("id").asText();
        String invoice = send(post(BASE + "/invoices"), invoice(LINE), 201).get("id").asText();
        UUID contract = contract();
        String installment = send(post(BASE + "/installments/deposits"), deposit(contract, "10"), 201).get("id").asText();
        String agreement = send(post(BASE + "/settlements/agreements"), "{\"linkedContractId\":\"" + contract
                + "\",\"dealType\":\"FLAT_FEE\",\"guaranteedAmount\":500}", 201).get("id").asText();
        String settlement = send(post(BASE + "/settlements/agreements/" + agreement + "/calculate"), null, 200).get("id").asText();

        RequestPostProcessor other = promoter(newPromoter());
        String cost = "{\"category\":\"FIXED\",\"subcategory\":\"OTHER\",\"budgetedAmount\":1}";
        for (MockHttpServletRequestBuilder request : List.of(
                get(BASE + "/events/" + event + "/plan"), get(BASE + "/events/" + event + "/pnl"),
                json(post(BASE + "/events/" + event + "/plan"), "{}"), json(post(BASE + "/plans/" + plan + "/cost-lines"), cost),
                json(post(BASE + "/invoices"), invoice(LINE)), get(BASE + "/invoices/" + invoice + "/pdf"), post(BASE + "/invoices/" + invoice + "/mark-paid"),
                json(post(BASE + "/invoices/" + invoice + "/rectify"), "{\"reason\":\"No\"}"),
                json(post(BASE + "/installments/deposits"), deposit(contract, "10")), post(BASE + "/installments/" + installment + "/cancel"),
                post(BASE + "/settlements/agreements/" + agreement + "/calculate"), delete(BASE + "/settlements/agreements/" + agreement),
                get(BASE + "/settlements/" + settlement), post(BASE + "/settlements/" + settlement + "/approve"),
                json(post(BASE + "/settlements/" + settlement + "/correct"), "{\"dealType\":\"FLAT_FEE\",\"guaranteedAmount\":1}"))) {
            expect(request.with(other), 404);
        }
        for (String list : List.of("/invoices/events/" + event, "/installments/contracts/" + contract, "/settlements", "/supplier-invoices/events/" + event)) {
            assertThat(expect(get(BASE + list).with(other), 200).get("total").asInt()).as(list).isZero();
        }
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType("application/json").content(body);
    }

    private static int sequence(JsonNode invoice) {
        String number = invoice.get("invoiceNumber").asText();
        assertThat(number).matches("INV-" + TODAY.getYear() + "-\\d{3,}");
        return Integer.parseInt(number.substring(number.lastIndexOf('-') + 1));
    }

    private void pay(String installment) throws Exception {
        send(post(BASE + "/installments/" + installment + "/pay"), "{\"paidDate\":\"" + TODAY + "\",\"paymentMethod\":\"Transferencia\"}", 200);
    }

    private String invoice(String lines) {
        return "{\"linkedEventId\":\"" + event + "\",\"recipientName\":\"Marca SA\",\"recipientTaxId\":\"A00000000\","
                + "\"recipientAddress\":\"Calle 1, Girona\",\"recipientCountry\":\"ES\",\"recipientEmail\":\"marca@example.com\","
                + "\"lines\":[" + lines + "],\"issueDate\":\"" + TODAY + "\",\"dueDate\":\"" + TODAY.plusDays(30) + "\"}";
    }

    private static String deposit(UUID contract, String amount) {
        return "{\"linkedContractId\":\"" + contract + "\",\"amount\":" + amount + ",\"dueDate\":\"" + TODAY.plusDays(10) + "\",\"description\":\"Al firmar\"}";
    }

    private UUID contract() {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO contracts (id, promoter_id, type, status, reference_number, party_b_name, fee_amount, fee_currency,
                                       linked_event_id, created_at, updated_at)
                VALUES (?, ?, 'PERFORMANCE', 'SIGNED', ?, 'Banda', 500, 'EUR', ?, now(), now())""",
                id, PROMOTER, "T-" + id.toString().substring(0, 8), event);
        return id;
    }

    private void concertIsOver() {
        jdbc.update("UPDATE events SET event_date = now() - interval '1 day' WHERE id = ?", event);
    }

    private String installmentStatus(String id) {
        return jdbc.queryForObject("SELECT status FROM payment_installments WHERE id = ?::uuid", String.class, id);
    }

    private void sell(int tickets, String price) {
        for (int i = 0; i < tickets; i++) {
            UUID id = UUID.randomUUID();
            jdbc.update("INSERT INTO tickets (id, user_id, event_id, qr_code, status, purchased_at, price_paid) VALUES (?, ?, ?, ?, 'USED', now(), ?::numeric)",
                    id, user("Girona"), event, id.toString(), price);
        }
    }

    private static void amount(JsonNode node, String field, String expected) {
        assertThat(node.get(field).decimalValue()).as(field).isEqualByComparingTo(expected);
    }

    private JsonNode send(MockHttpServletRequestBuilder request, String body, int status) throws Exception {
        if (body != null) request.contentType("application/json").content(body);
        return expect(request.with(promoter(PROMOTER)), status);
    }
}
