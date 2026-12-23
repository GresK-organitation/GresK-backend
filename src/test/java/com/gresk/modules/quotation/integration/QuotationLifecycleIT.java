package com.gresk.modules.quotation.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.support.CommunityIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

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
    @DisplayName("Se genera desde el rider con el precio más barato, se completa a mano y se confirma")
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
        assertThat(sound.get("supplierId").asText()).isEqualTo(cheap);
        assertThat(sound.get("catalogItemId").asText()).isEqualTo(cheapItem);
        assertThat(sound.get("subtotal").decimalValue()).isEqualByComparingTo("200.20");
        JsonNode water = line(quote, "Agua");
        assertThat(water.get("riderType").asText()).isEqualTo("HOSPITALITY");
        assertThat(water.get("supplierId").isNull()).isTrue();
        assertThat(water.get("subtotal").decimalValue()).isZero();
        assertThat(quote.get("totalEstimatedCost").decimalValue()).isEqualByComparingTo("200.20");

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

        JsonNode usage = expect(mine(get(SUPPLIERS + "/" + catering + "/usage")), 200);
        assertThat(usage.findValuesAsText("eventId")).containsExactly(event.toString());
        assertThat(usage.findValue("subtotal").decimalValue()).isEqualByComparingTo("2.10");
        assertThat(expect(mine(get(SUPPLIERS + "/usage-summary")), 200).findValuesAsText("supplierId")).contains(cheap, catering).doesNotContain(expensive);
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
