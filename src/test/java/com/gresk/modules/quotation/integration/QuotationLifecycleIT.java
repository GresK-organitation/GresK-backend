package com.gresk.modules.quotation.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.support.CommunityIntegrationTest;
import com.gresk.support.Concurrently;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.stream.Stream;

import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/** La cotización de un concierto, del rider al total, por HTTP y contra PostgreSQL. */
class QuotationLifecycleIT extends CommunityIntegrationTest {

    private static final String RIDERS = "/api/v1/riders";
    private static final String SUPPLIERS = "/api/v1/suppliers";

    @Test
    @DisplayName("Se genera desde el rider sin proveedores, sugiere el más barato, la promotora elige y se confirma")
    void recorrido() throws Exception {
        retireSuppliers();
        UUID artist = artist("Cotizado");
        rider(artist);
        UUID event = event(artist, Instant.now().plus(20, ChronoUnit.DAYS), 41.4, 2.1);
        String cheap = supplier("Barato", "SOUND");
        String expensive = supplier("Caro", "SOUND");
        String cheapItem = price(cheap, "SOUND", "PA", "100.10", "EUR");
        price(expensive, "SOUND", "PA", "300", "EUR");
        String url = "/api/v1/events/" + event + "/quote";

        JsonNode quote = expect(send(post(url), "{\"currency\":\"EUR\"}"), 201);
        assertThat(quote.get("status").asText()).isEqualTo("DRAFT");
        JsonNode sound = line(quote, "PA");
        assertThat(sound.get("riderType").asText()).isEqualTo("TECHNICAL");
        assertThat(sound.get("quantity").asInt()).isEqualTo(2);
        assertThat(sound.get("supplierId").isNull()).isTrue();
        JsonNode water = line(quote, "Agua");
        assertThat(water.get("riderType").asText()).isEqualTo("HOSPITALITY");
        assertThat(water.get("supplierId").isNull()).isTrue();
        assertThat(water.get("subtotal").decimalValue()).isZero();
        assertThat(quote.get("totalEstimatedCost").decimalValue()).isZero();

        JsonNode suggestions = expect(mine(get(url + "/suggestions")), 200);
        assertThat(suggestions.findValuesAsText("lineId")).containsExactly(sound.get("id").asText());
        assertThat(suggestions.at("/0/supplierId").asText()).isEqualTo(cheap);
        assertThat(suggestions.at("/0/catalogItemId").asText()).isEqualTo(cheapItem);
        String chosen = "{\"supplierId\":\"" + cheap + "\",\"catalogItemId\":\"" + cheapItem + "\"}";
        quote = expect(send(post(url + "/lines/" + sound.get("id").asText() + "/supplier"), chosen), 200);
        assertThat(quote.get("totalEstimatedCost").decimalValue()).isEqualByComparingTo("200.20");
        assertThat(expect(mine(get(url + "/suggestions")), 200)).isEmpty();

        String catering = supplier("Cocina", "CATERING");
        String bottle = price(catering, "CATERING", "Botella", "0.35", "EUR");
        String assignment = "{\"supplierId\":\"" + catering + "\",\"catalogItemId\":\"" + bottle + "\"}";
        JsonNode assigned = expect(send(post(url + "/lines/" + water.get("id").asText() + "/supplier"), assignment), 200);
        assertThat(line(assigned, "Agua").get("subtotal").decimalValue()).isEqualByComparingTo("2.10");
        assertThat(assigned.get("totalEstimatedCost").decimalValue()).isEqualByComparingTo("202.30");

        assertThat(expect(mine(post(url + "/confirm")), 200).get("status").asText()).isEqualTo("CONFIRMED");
        assertThat(problem(mine(post(url + "/confirm")), 409)).isEqualTo("QUOTE_ALREADY_CONFIRMED");
        assertThat(expect(mine(get(url)), 200).get("totalEstimatedCost").decimalValue()).isEqualByComparingTo("202.30");
        assertThat(problem(send(post(url), "{\"currency\":\"EUR\"}"), 409)).isEqualTo("QUOTE_ALREADY_EXISTS");

        assertThat(expect(mine(get(url)), 200).get("lines").findValuesAsText("description")).containsExactly("PA", "Agua");
        assertThat(problem(send(post(url + "/lines/" + water.get("id").asText() + "/supplier"), assignment), 409)).isEqualTo("QUOTE_ALREADY_CONFIRMED");

        JsonNode usage = expect(mine(get(SUPPLIERS + "/" + catering + "/usage")), 200);
        assertThat(usage.findValuesAsText("eventId")).containsExactly(event.toString());
        assertThat(usage.findValue("subtotal").decimalValue()).isEqualByComparingTo("2.10");
        assertThat(expect(mine(get(SUPPLIERS + "/usage-summary").param("size", "100")), 200).findValuesAsText("supplierId")).contains(cheap, catering).doesNotContain(expensive);
    }

    @Test
    @DisplayName("Sin artista no hay cotización, y sin rider sale vacía")
    void sinArtistaOSinRider() throws Exception {
        UUID artist = artist("Sin rider");
        UUID event = event(artist, Instant.now().plus(20, ChronoUnit.DAYS), 41.4, 2.1);
        String url = "/api/v1/events/" + event + "/quote";
        assertThat(problem(mine(get(url)), 404)).isEqualTo("QUOTE_NOT_FOUND");
        JsonNode empty = expect(send(post(url), "{\"currency\":\"EUR\"}"), 201);
        assertThat(empty.get("lines")).isEmpty();
        assertThat(empty.get("totalEstimatedCost").decimalValue()).isZero();

        UUID alone = event(artist, Instant.now().plus(21, ChronoUnit.DAYS), 41.4, 2.1);
        jdbc.update("DELETE FROM event_artists WHERE event_id = ?", alone);
        assertThat(problem(send(post("/api/v1/events/" + alone + "/quote"), "{\"currency\":\"EUR\"}"), 422)).isEqualTo("EVENT_HAS_NO_ARTIST");
    }

    @Test
    @DisplayName("A mano no se puede asignar a un proveedor ajeno, de baja ni un precio en otra moneda")
    void asignacionesNoValidas() throws Exception {
        UUID artist = artist("Reglas");
        rider(artist);
        String url = "/api/v1/events/" + event(artist, Instant.now().plus(20, ChronoUnit.DAYS), 41.4, 2.1) + "/quote";
        JsonNode quote = expect(send(post(url), "{\"currency\":\"EUR\"}"), 201);
        String line = url + "/lines/" + line(quote, "Agua").get("id").asText() + "/supplier";
        String dollars = supplier("Dólares", "CATERING");
        String body = "{\"supplierId\":\"%s\",\"catalogItemId\":\"%s\"}";
        assertThat(problem(send(post(line), body.formatted(dollars, price(dollars, "CATERING", "Agua", "1", "USD"))), 422)).isEqualTo("QUOTE_CURRENCY_MISMATCH");

        String euros = price(dollars, "CATERING", "Agua", "1", "EUR");
        assertThat(problem(send(post(url + "/lines/" + UUID.randomUUID() + "/supplier"), body.formatted(dollars, euros)), 404)).isEqualTo("QUOTE_LINE_NOT_FOUND");
        UUID other = newPromoter();
        jdbc.update("UPDATE suppliers SET promoter_id = ? WHERE id = ?", other, UUID.fromString(dollars));
        assertThat(problem(send(post(line), body.formatted(dollars, euros)), 404)).isEqualTo("SUPPLIER_NOT_FOUND");
        jdbc.update("UPDATE suppliers SET promoter_id = ?, active = false WHERE id = ?", PROMOTER, UUID.fromString(dollars));
        assertThat(problem(send(post(line), body.formatted(dollars, euros)), 422)).isEqualTo("SUPPLIER_INACTIVE");

        for (MockHttpServletRequestBuilder request : List.of(get(url), get(url + "/suggestions"), post(url + "/confirm"), post(line).content(body.formatted(dollars, euros)),
                post(url).content("{\"currency\":\"EUR\"}"))) {
            expect(request.with(promoter(other)).contentType(MediaType.APPLICATION_JSON), 404);
        }
        assertThat(expect(mine(get(url)), 200).get("status").asText()).isEqualTo("DRAFT");
    }

    @Test
    @DisplayName("Cotizar o confirmar varias veces a la vez solo vale una")
    void aLaVez() throws Exception {
        String url = "/api/v1/events/" + event(artist("Carrera"), Instant.now().plus(20, ChronoUnit.DAYS), 41.4, 2.1) + "/quote";
        List<Callable<Integer>> creations = Stream.generate(() -> statusOf(send(post(url), "{\"currency\":\"EUR\"}"))).limit(4).toList();
        assertThat(Concurrently.run(creations)).containsOnlyOnce(201).containsOnly(201, 409);
        List<Callable<Integer>> confirmations = Stream.generate(() -> statusOf(mine(post(url + "/confirm")))).limit(4).toList();
        assertThat(Concurrently.run(confirmations)).containsOnlyOnce(200).containsOnly(200, 409);
    }

    @Test
    @DisplayName("El uso de un proveedor suma por moneda y sale del concierto más reciente al más antiguo")
    void usoPorMoneda() throws Exception {
        String supplier = supplier("Internacional", "CATERING");
        String euros = price(supplier, "CATERING", "Agua", "0.35", "EUR");
        String dollars = price(supplier, "CATERING", "Agua", "0.40", "USD");
        UUID first = quoted("EUR", supplier, euros, 10);
        UUID last = quoted("USD", supplier, dollars, 30);

        JsonNode lines = expect(mine(get(SUPPLIERS + "/" + supplier + "/usage")), 200);
        assertThat(lines.get("total").asInt()).isEqualTo(2);
        assertThat(lines.findValuesAsText("eventId")).containsExactly(last.toString(), first.toString());
        JsonNode second = expect(mine(get(SUPPLIERS + "/" + supplier + "/usage").param("page", "1").param("size", "1")), 200);
        assertThat(second.findValuesAsText("eventId")).containsExactly(first.toString());

        JsonNode summary = null;
        for (JsonNode one : expect(mine(get(SUPPLIERS + "/usage-summary").param("size", "100")), 200).get("content")) {
            if (one.get("supplierId").asText().equals(supplier)) summary = one;
        }
        assertThat(summary.get("eventsCount").asInt()).isEqualTo(2);
        assertThat(summary.at("/totals/0/amount").decimalValue()).isEqualByComparingTo("2.40");
        assertThat(summary.at("/totals/0/currency").asText()).isEqualTo("USD");
        assertThat(summary.at("/totals/1/amount").decimalValue()).isEqualByComparingTo("2.10");
        assertThat(expect(get(SUPPLIERS + "/" + supplier + "/usage").with(promoter(newPromoter())), 200).get("total").asInt()).isZero();
    }

    /** Un concierto cotizado en el que ese proveedor pone el agua. */
    private UUID quoted(String currency, String supplier, String item, int days) throws Exception {
        UUID artist = artist("Uso");
        rider(artist);
        UUID event = event(artist, Instant.now().plus(days, ChronoUnit.DAYS), 41.4, 2.1);
        String url = "/api/v1/events/" + event + "/quote";
        JsonNode quote = expect(send(post(url), "{\"currency\":\"" + currency + "\"}"), 201);
        expect(send(post(url + "/lines/" + line(quote, "Agua").get("id").asText() + "/supplier"),
                "{\"supplierId\":\"" + supplier + "\",\"catalogItemId\":\"" + item + "\"}"), 200);
        return event;
    }

    /** La promotora de prueba se comparte: los precios que dejan otros tests no cuentan aquí. */
    private void retireSuppliers() {
        jdbc.update("UPDATE suppliers SET active = false WHERE promoter_id = ?", PROMOTER);
    }

    /** Un rider listo que pide dos PA y seis botellas de agua. */
    private void rider(UUID artist) throws Exception {
        String url = RIDERS + "/" + expect(send(post(RIDERS), "{\"artistId\":\"" + artist + "\",\"name\":\"Rider\"}"), 201).get("id").asText();
        String item = "{\"category\":\"%s\",\"description\":\"%s\",\"quantity\":%d,\"required\":true}";
        expect(send(post(url + "/line-items"), item.formatted("SOUND_PA", "PA", 2)), 201);
        expect(send(post(url + "/line-items"), item.formatted("CATERING", "Agua", 6)), 201);
        expect(send(put(url), "{\"stageDimensions\":{\"widthMeters\":8,\"depthMeters\":6,\"powerOutlets\":6,\"hasDrumRiser\":true}}"), 200);
        expect(mine(post(url + "/publish")), 200);
    }

    private String supplier(String name, String specialty) throws Exception {
        return expect(send(post(SUPPLIERS), "{\"name\":\"%s\",\"specialties\":[\"%s\"]}".formatted(name, specialty)), 201).get("id").asText();
    }

    private String price(String supplier, String category, String name, String amount, String currency) throws Exception {
        return expect(send(post(SUPPLIERS + "/" + supplier + "/catalog-items"),
                "{\"category\":\"%s\",\"itemName\":\"%s\",\"unitPriceAmount\":%s,\"unitPriceCurrency\":\"%s\",\"pricingUnit\":\"PER_UNIT\"}"
                        .formatted(category, name, amount, currency)), 201).get("id").asText();
    }

    private static JsonNode line(JsonNode quote, String description) {
        for (JsonNode line : quote.get("lines")) if (line.get("description").asText().equals(description)) return line;
        throw new AssertionError("Sin " + description);
    }

    private String problem(MockHttpServletRequestBuilder request, int status) throws Exception {
        return expect(request, status).get("code").asText();
    }

    private static MockHttpServletRequestBuilder mine(MockHttpServletRequestBuilder request) {
        return request.with(promoter(PROMOTER));
    }

    private static MockHttpServletRequestBuilder send(MockHttpServletRequestBuilder request, String body) {
        return mine(request).contentType(MediaType.APPLICATION_JSON).content(body);
    }
}
