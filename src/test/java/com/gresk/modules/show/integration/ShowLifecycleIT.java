package com.gresk.modules.show.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.support.CommunityIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.UUID;

import static com.gresk.support.Callers.admin;
import static com.gresk.support.Callers.image;
import static com.gresk.support.Callers.json;
import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/** De la idea a la liquidación de una producción, por HTTP y contra PostgreSQL. */
class ShowLifecycleIT extends CommunityIntegrationTest {

    private static final UUID OTHER = UUID.fromString("11111111-1111-1111-1111-111111111102");
    private static final String SHOWS = "/api/v1/shows";
    private static final String LISTING = """
            {"genres":["INDIE"],"ticketPrice":20,"currency":"EUR","totalCapacity":%d,"description":"Gira","artistIds":["%s"]}""";

    @Test
    @DisplayName("Borrador, opción, confirmación, venta, ejecución, fin y liquidación")
    void recorridoCompleto() throws Exception {
        UUID artist = artist("Cabeza " + UUID.randomUUID());
        String show = create("Gira");
        String url = SHOWS + "/" + show;
        assertThat(problem(send(post(url + "/hold"), "{\"holdDurationHours\":24}"), 422)).isEqualTo("INCOMPLETE_SHOW");

        String venue = venue(500);
        JsonNode withVenue = expect(send(put(url + "/venue"), selectVenue(venue)), 200);
        assertThat(withVenue.at("/venueBooking/confirmedCapacity").asInt()).isEqualTo(500);
        assertThat(withVenue.at("/venueBooking/city").asText()).isEqualTo("Barcelona");

        JsonNode report = expect(send(post(url + "/simulate"), SIMULATION), 200);
        assertThat(report.get("breakEvenAttendees").asInt()).isEqualTo(112);
        assertThat(report.get("breakEvenPercentOfCapacity").asDouble()).isEqualTo(22.4);
        assertThat(report.get("projectedAttendance").asInt()).isEqualTo(400);
        assertThat(report.get("projectedProfit").asDouble()).isEqualTo(5200);
        assertThat(report.get("viable").asBoolean()).isTrue();

        assertThat(problem(listing(url, 501, artist), 422)).isEqualTo("VENUE_CAPACITY_EXCEEDED");
        JsonNode listed = expect(listing(url, 300, artist), 200);
        UUID event = UUID.fromString(listed.get("linkedMarketplaceEventId").asText());
        assertThat(expect(listing(url, 350, artist), 200).get("linkedMarketplaceEventId").asText()).isEqualTo(event.toString());
        assertThat(jdbc.queryForMap("SELECT status, total_capacity, title FROM events WHERE id = ?", event))
                .containsEntry("status", "DRAFT").containsEntry("total_capacity", 350).containsEntry("title", "Gira");

        JsonNode held = expect(send(post(url + "/hold"), "{\"holdDurationHours\":24}"), 200);
        assertThat(held.get("status").asText()).isEqualTo("OPCION_HOLD");
        assertThat(held.at("/holdWindow/expired").asBoolean()).isFalse();
        assertThat(problem(post(url + "/confirm"), 422)).isEqualTo("INCOMPLETE_SHOW");   // la sala aún no está verificada
        expect(post("/api/v1/venues/" + venue + "/verify").with(admin()), 200);
        assertThat(problem(post(url + "/open-sales"), 422)).isEqualTo("INVALID_SHOW_STATUS_TRANSITION");

        assertThat(status(post(url + "/confirm"))).isEqualTo("CONFIRMADO");
        assertThat(problem(send(put(url), DETAILS), 422)).isEqualTo("INVALID_SHOW_STATUS_TRANSITION");
        assertThat(status(post(url + "/open-sales"))).isEqualTo("EN_VENTA");
        assertThat(jdbc.queryForObject("SELECT status FROM events WHERE id = ?", String.class, event)).isEqualTo("PUBLISHED");
        assertThat(status(post(url + "/start-execution"))).isEqualTo("EN_EJECUCION");
        assertThat(problem(post(url + "/cancel"), 422)).isEqualTo("INVALID_SHOW_STATUS_TRANSITION");
        assertThat(status(post(url + "/finish"))).isEqualTo("FINALIZADO");

        String settlement = "{\"actualAttendance\":320,\"actualRevenue\":6400.50,\"actualCosts\":3000}";
        JsonNode settled = expect(send(post(url + "/settle"), settlement), 200);
        assertThat(settled.at("/settlement/netResult").asDouble()).isEqualTo(3400.5);
        assertThat(problem(send(post(url + "/settle"), settlement), 409)).isEqualTo("SHOW_ALREADY_SETTLED");

        assertThat(timeline(show).findValuesAsText("description")).containsExactly(
                "Cambio de estado: BORRADOR -> OPCION_HOLD", "Cambio de estado: OPCION_HOLD -> CONFIRMADO",
                "Cambio de estado: CONFIRMADO -> EN_VENTA", "Cambio de estado: EN_VENTA -> EN_EJECUCION",
                "Cambio de estado: EN_EJECUCION -> FINALIZADO", "Cambio de estado: FINALIZADO -> LIQUIDADO");
    }

    @Test
    @DisplayName("Duplicar copia recinto, simulación y ficha, pero ni fecha ni estado")
    void duplicar() throws Exception {
        UUID artist = artist("Residente " + UUID.randomUUID());
        String url = SHOWS + "/" + create("Residencia");
        expect(send(put(url + "/venue"), selectVenue(venue(200))), 200);
        expect(send(post(url + "/simulate"), SIMULATION), 200);
        JsonNode source = expect(listing(url, 100, artist), 200);

        JsonNode copy = expect(send(post(url + "/duplicate"), "{\"name\":\"Residencia 2\"}"), 201);
        assertThat(copy.get("id").asText()).isNotEqualTo(source.get("id").asText());
        assertThat(copy.get("name").asText()).isEqualTo("Residencia 2");
        assertThat(copy.get("status").asText()).isEqualTo("BORRADOR");
        assertThat(copy.get("scheduledDate").isNull()).isTrue();
        assertThat(copy.get("venueBooking")).isEqualTo(source.get("venueBooking"));
        assertThat(copy.at("/financialSimulation/costLineItems")).hasSize(2);
        assertThat(jdbc.queryForMap("SELECT title, total_capacity, description, status FROM events WHERE id = ?",
                UUID.fromString(copy.get("linkedMarketplaceEventId").asText())))
                .containsEntry("title", "Residencia 2").containsEntry("total_capacity", 100)
                .containsEntry("description", "Gira").containsEntry("status", "DRAFT");
    }

    @Test
    @DisplayName("Cancelar guarda el motivo y lo apunta en la bitácora, junto a lo que escribe la promotora")
    void cancelarYBitacora() throws Exception {
        String show = create("Se cae");
        String note = "{\"type\":\"AGREEMENT\",\"actor\":\"Marta\",\"description\":\"Acordado\",\"relatedParty\":\"Agencia\",\"attachmentAssetIds\":[\"doc-1\"]}";
        JsonNode entry = expect(send(post(SHOWS + "/" + show + "/timeline"), note), 201);
        assertThat(entry.at("/attachments/0").asText()).isEqualTo("doc-1");

        JsonNode cancelled = expect(send(post(SHOWS + "/" + show + "/cancel"), "{\"reason\":\"Lluvia\"}"), 200);
        assertThat(cancelled.get("status").asText()).isEqualTo("CANCELADO");
        assertThat(cancelled.get("cancellationReason").asText()).isEqualTo("Lluvia");
        assertThat(timeline(show).findValuesAsText("type")).containsExactly("AGREEMENT", "STATUS_CHANGE", "DECISION");
    }

    @Test
    @DisplayName("Los datos no válidos se rechazan antes de llegar al caso de uso")
    void validacion() throws Exception {
        assertThat(problem(send(post(SHOWS), "{\"name\":\"\"}"), 400)).isEqualTo("VALIDATION_FAILED");
        String url = SHOWS + "/" + create("Válido");
        assertThat(problem(send(post(url + "/hold"), "{\"holdDurationHours\":0}"), 400)).isEqualTo("VALIDATION_FAILED");
        assertThat(problem(send(post(url + "/simulate"), "{\"avgTicketPrice\":0,\"currency\":\"EUR\"}"), 400)).isEqualTo("VALIDATION_FAILED");
        assertThat(problem(send(post(url + "/simulate"), SIMULATION), 422)).isEqualTo("INCOMPLETE_SHOW");
        expect(get(SHOWS + "/" + UUID.randomUUID()).with(promoter(PROMOTER)), 404);
        expect(get(SHOWS + "/" + create("Mío")).with(promoter(OTHER)), 403);
    }

    @Test
    @DisplayName("El listado filtra por estado y solo enseña las producciones propias")
    void listado() throws Exception {
        String mine = create("Listada");
        JsonNode all = expect(get(SHOWS).with(promoter(PROMOTER)), 200);
        assertThat(all.findValuesAsText("id")).contains(mine);
        assertThat(expect(get(SHOWS).param("status", "LIQUIDADO").with(promoter(PROMOTER)), 200).findValuesAsText("id")).doesNotContain(mine);
        assertThat(expect(get(SHOWS).with(promoter(OTHER)), 200).findValuesAsText("id")).doesNotContain(mine);
    }

    private static final String DETAILS = "{\"name\":\"Otra\",\"scheduledDate\":\"2030-05-01T20:00:00Z\"}";
    private static final String SIMULATION = """
            {"avgTicketPrice":20,"expectedSelloutPercent":80,"currency":"EUR","costLineItems":[
             {"category":"VENUE_RENTAL","label":"Sala","amount":2000,"nature":"FIXED"},
             {"category":"TICKETING_FEES","label":"Comisión","amount":2,"nature":"VARIABLE_PER_ATTENDEE"}]}""";

    private String create(String name) throws Exception {
        return expect(send(post(SHOWS), "{\"name\":\"" + name + "\",\"tentativeDate\":\"2030-05-01T20:00:00Z\"}"), 201).get("id").asText();
    }

    /** Una sala propuesta por la promotora, sin verificar, con un aforo {@code PISTA}. */
    private String venue(int capacity) throws Exception {
        String id = expect(send(post("/api/v1/venues"), """
                {"name":"Sala %s","street":"Carrer 1","city":"Barcelona","country":"España","latitude":41.4,"longitude":2.1}"""
                .formatted(UUID.randomUUID())), 201).get("id").asText();
        expect(send(post("/api/v1/venues/" + id + "/capacity-configurations"),
                "{\"code\":\"PISTA\",\"label\":\"Pista\",\"layout\":\"STANDING\",\"maxCapacity\":" + capacity + "}"), 201);
        return id;
    }

    private static String selectVenue(String venue) {
        return "{\"venueId\":\"" + venue + "\",\"capacityConfigCode\":\"PISTA\"}";
    }

    private static MockHttpServletRequestBuilder listing(String url, int capacity, UUID artist) {
        return multipart(HttpMethod.PUT, url + "/listing").file(json("data", LISTING.formatted(capacity, artist)))
                .file(image("coverImage")).with(promoter(PROMOTER));
    }

    private static MockHttpServletRequestBuilder send(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body).with(promoter(PROMOTER));
    }

    private String status(MockHttpServletRequestBuilder request) throws Exception {
        return expect(request.with(promoter(PROMOTER)), 200).get("status").asText();
    }

    private String problem(MockHttpServletRequestBuilder request, int status) throws Exception {
        return expect(request.with(promoter(PROMOTER)), status).get("code").asText();
    }

    private JsonNode timeline(String show) throws Exception {
        return expect(get(SHOWS + "/" + show + "/timeline").with(promoter(PROMOTER)), 200);
    }
}
