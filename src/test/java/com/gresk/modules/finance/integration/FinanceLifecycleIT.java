package com.gresk.modules.finance.integration;

import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.support.CommunityIntegrationTest;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** El dinero de un concierto de principio a fin, por HTTP y contra PostgreSQL. */
class FinanceLifecycleIT extends CommunityIntegrationTest {

    private static final String BASE = "/api/v1/finance";

    private UUID event;

    @BeforeEach
    void setUp() {
        event = event(artist("Banda"), Instant.now().plus(30, ChronoUnit.DAYS), 41.98, 2.82);
    }

    @Test
    void budgetAndProfitAndLossAddUp() throws Exception {
        sell(10, "20.00");
        String plan = send(post(BASE + "/events/" + event + "/plan"), "{\"deviationThresholdPercentage\":5}", 201).get("id").asText();
        send(post(BASE + "/events/" + event + "/plan"), "{}", 409);
        JsonNode lines = send(post(BASE + "/plans/" + plan + "/cost-lines"), """
                {"category":"FIXED","subcategory":"VENUE_RENTAL","description":"Sala","budgetedAmount":80.50}""", 200).get("costLines");
        send(post(BASE + "/plans/" + plan + "/cost-lines"), """
                {"category":"VARIABLE","subcategory":"SGAE_ROYALTIES","description":"SGAE","variablePercentage":8.5}""", 200);

        JsonNode pnl = send(get(BASE + "/events/" + event + "/pnl"), null, 200);
        amount(pnl, "grossRevenue", "200.00");
        amount(pnl, "totalFixedCosts", "80.50");
        amount(pnl, "totalVariableCosts", "17.00");
        amount(pnl, "netProfit", "102.50");
        amount(pnl.get("costBreakdown"), "SGAE_ROYALTIES", "17.00");
        assertThat(pnl.get("ticketsSold").asInt()).isEqualTo(10);

        String line = lines.get(0).get("id").asText();
        send(put(BASE + "/plans/" + plan + "/cost-lines/" + line), """
                {"category":"FIXED","subcategory":"VENUE_RENTAL","description":"Sala","budgetedAmount":300}""", 200);
        amount(send(get(BASE + "/events/" + event + "/pnl"), null, 200), "netProfit", "-117.00");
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
                {"paidDate":"2026-12-01","paymentMethod":"Transferencia","withholdingKind":"IRPF_DOMESTIC"}""", 200);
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
        sell(50, "20.00");
        UUID contract = contract();
        String deposit = send(post(BASE + "/installments/deposits"), deposit(contract, "200"), 201).get("id").asText();
        pay(deposit);
        String agreement = send(post(BASE + "/settlements/agreements"), "{\"linkedContractId\":\"" + contract
                + "\",\"dealType\":\"VERSUS\",\"guaranteedAmount\":500,\"artistPercentage\":70}", 201).get("id").asText();
        send(post(BASE + "/settlements/agreements"), "{\"linkedContractId\":\"" + contract
                + "\",\"dealType\":\"FLAT_FEE\",\"guaranteedAmount\":500}", 409);

        JsonNode settlement = send(post(BASE + "/settlements/agreements/" + agreement + "/calculate"), null, 200);
        amount(settlement, "grossBoxOffice", "1000.00");
        amount(settlement, "percentageComponent", "700.00");
        amount(settlement, "artistPayableAmount", "700.00");
        String id = settlement.get("id").asText();
        assertThat(send(post(BASE + "/settlements/" + id + "/approve"), null, 200).get("status").asText()).isEqualTo("APPROVED");
        send(delete(BASE + "/settlements/agreements/" + agreement), null, 422);

        assertThat(jdbc.queryForObject("SELECT amount FROM payment_installments WHERE linked_settlement_id = ?::uuid", BigDecimal.class, id))
                .isEqualByComparingTo("500.00");
        pay(jdbc.queryForObject("SELECT id::text FROM payment_installments WHERE linked_settlement_id = ?::uuid", String.class, id));
        assertThat(send(get(BASE + "/settlements/" + id), null, 200).get("status").asText()).isEqualTo("PAID");
        send(post(BASE + "/settlements/" + id + "/void"), null, 422);
    }

    @Test
    void supplierInvoiceIsComparedWithItsBudgetAndPaidOnceValidated() throws Exception {
        String plan = send(post(BASE + "/events/" + event + "/plan"), "{}", 201).get("id").asText();
        String line = send(post(BASE + "/plans/" + plan + "/cost-lines"), """
                {"category":"FIXED","subcategory":"PRODUCTION","description":"Sonido","budgetedAmount":100}""", 200)
                .get("costLines").get(0).get("id").asText();
        JsonNode invoice = send(post(BASE + "/supplier-invoices"), "{\"linkedEventId\":\"" + event + "\",\"linkedCostLineId\":\"" + line + "\","
                + "\"supplierName\":\"Sonido SL\",\"supplierInvoiceNumber\":\"A-1\",\"amount\":150,\"taxAmount\":31.50,"
                + "\"issueDate\":\"2026-12-01\",\"dueDate\":\"2026-12-31\"}", 201);
        amount(invoice, "total", "181.50");
        assertThat(invoice.get("deviationExceedsThreshold").asBoolean()).isTrue();
        String id = invoice.get("id").asText();
        send(post(BASE + "/supplier-invoices/" + id + "/mark-paid"), null, 422);
        assertThat(send(post(BASE + "/supplier-invoices/" + id + "/validate"), null, 200).get("status").asText()).isEqualTo("VALIDATED");
        assertThat(send(post(BASE + "/supplier-invoices/" + id + "/mark-paid"), null, 200).get("status").asText()).isEqualTo("PAID");
        send(post(BASE + "/supplier-invoices/" + id + "/dispute"), "{\"reason\":\"No\"}", 422);
    }

    private void pay(String installment) throws Exception {
        send(post(BASE + "/installments/" + installment + "/pay"), "{\"paidDate\":\"2026-12-01\",\"paymentMethod\":\"Transferencia\"}", 200);
    }

    private String invoice(String lines) {
        return "{\"linkedEventId\":\"" + event + "\",\"recipientName\":\"Marca SA\",\"recipientTaxId\":\"A00000000\","
                + "\"recipientAddress\":\"Calle 1, Girona\",\"recipientCountry\":\"ES\",\"recipientEmail\":\"marca@example.com\","
                + "\"lines\":[" + lines + "],\"issueDate\":\"2026-12-01\",\"dueDate\":\"2026-12-31\"}";
    }

    private static String deposit(UUID contract, String amount) {
        return "{\"linkedContractId\":\"" + contract + "\",\"amount\":" + amount + ",\"dueDate\":\"2026-12-10\",\"description\":\"Al firmar\"}";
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
